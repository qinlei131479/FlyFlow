package cc.flyflow.plugins.flowable.listeners.event_listener_impl;

import cc.flyflow.plugins.flowable.listeners.EventListenerStrategy;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.ExecutionUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.dto.FlowSettingDto;
import cc.flyflow.outer.api.dto.ProcessInstanceRecordParamDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.dto.processinstance.BuildDataTitleParamDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.event.impl.FlowableProcessStartedEventImpl;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.*;

/**
 * 流程开始了
 *
 * @author: xiaoge
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessStartedEventListener implements EventListenerStrategy, InitializingBean {

    private final RuntimeService runtimeService;

    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {

        //流程开始了
        FlowableProcessStartedEventImpl flowableProcessStartedEvent = (FlowableProcessStartedEventImpl) event;

        ExecutionEntityImpl entity = (ExecutionEntityImpl) flowableProcessStartedEvent.getEntity();
        DelegateExecution execution = flowableProcessStartedEvent.getExecution();
        String flowId = entity.getProcessDefinitionKey();
        String tenantId = entity.getTenantId();
        String startUserId = FlowableUtils.getStartUserId(execution);
        // 设置流程名称
        BuildDataTitleParamDto buildDataTitleParamDto = new BuildDataTitleParamDto();
        buildDataTitleParamDto.setFlowId(flowId);
        buildDataTitleParamDto.setTenantId(tenantId);
        buildDataTitleParamDto.setStartUserId(startUserId);
        buildDataTitleParamDto.setVariables(execution.getVariables());

        String dataTitle = BizHttpUtil.buildProcessInstanceDataTitle(buildDataTitleParamDto, tenantId);
        execution.setVariable(PROCESS_INSTANCE_DATA_TITLE, dataTitle);

        //上级实例id 主要是涉及到子流程的
        String parentProcessInstanceId = flowableProcessStartedEvent.getNestedProcessInstanceId();
        {


            //支持自动跳过
            execution.setVariable(ENABLE_SKIP_EXPRESSION, true);
            if (CharSequenceUtil.isNotBlank(parentProcessInstanceId)) {
                //子流程发起人处理表单
                execution.setVariable(SUB_PROCESS_STARTER_NODE, true);
            } else {
                execution.setVariable(SUB_PROCESS_STARTER_NODE, false);
            }
        }

        //流程开始时间  这里存储是为了便于在任务里查询流程啥时候开始的  我的已办任务里就有一个查询条件是流程开始时间
        execution.setVariable(START_PROCESS_TIME, new Date());


        String processInstanceId = flowableProcessStartedEvent.getProcessInstanceId();

        //存入发起人id变量 之所以放这里 是因为子流程也会发起 就默认赋值了  存入这个变量是为了待办任务便于查询
        execution.setVariable(STARTER_USER_ID, startUserId);
        //存入上级流程实例id到流程变量
        if (CharSequenceUtil.isNotBlank(parentProcessInstanceId)) {
            execution.setVariable(PARENT_PROCESS_INSTANCE_ID, parentProcessInstanceId);
        }
        Map<String, Object> variables = execution.getVariables();
        FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(flowId, execution.getTenantId()).getData();
        {
            //流程编号
            String processInstanceBizCode = cc.flyflow.plugins.flowable.utils.FlowUtil.buildFlowCode(flowSettingDto.getCustomRule());

            execution.setVariable(PROCESS_INSTANCE_CODE, processInstanceBizCode);

            //触发流程开始事件
            ProcessInstanceRecordParamDto processInstanceRecordParamDto = new ProcessInstanceRecordParamDto();
            processInstanceRecordParamDto.setUserId(startUserId);
            processInstanceRecordParamDto.setMainDeptId(MapUtil.getStr(variables,
                    START_USER_MAIN_DEPTID_KEY));

            //判断发起人部门是否存在
            if (CharSequenceUtil.isBlank(processInstanceRecordParamDto.getMainDeptId())) {

                UserDto userDto = BizHttpUtil.queryUserInfo(startUserId, tenantId);

                String mainDeptId = userDto.getDeptIdList().get(0);
                processInstanceRecordParamDto.setMainDeptId(mainDeptId);

                //保存到流程变量里去
                execution.setVariable(START_USER_MAIN_DEPTID_KEY, processInstanceRecordParamDto.getMainDeptId());
            }

            processInstanceRecordParamDto.setParentProcessInstanceId(parentProcessInstanceId);
            processInstanceRecordParamDto.setFlowId(flowId);
            processInstanceRecordParamDto.setTenantId(tenantId);
            processInstanceRecordParamDto.setProcessInstanceId(processInstanceId);
            processInstanceRecordParamDto.setProcessInstanceBizKey(entity.getProcessInstanceBusinessKey());
            processInstanceRecordParamDto.setProcessInstanceBizCode(processInstanceBizCode);
            processInstanceRecordParamDto.setFormData(JsonUtil.toJSONString(variables));
            processInstanceRecordParamDto.setName(dataTitle);
            processInstanceRecordParamDto.setParentProcessNodeId(MapUtil.getStr(variables,
                    SUB_PROCESS_PARENT_NODE_ID));
            //判断是子流程启动
            if (CharSequenceUtil.isNotBlank(parentProcessInstanceId)) {
                String superExecutionId = execution.getParent().getSuperExecutionId();
                String parentExecutionId = ExecutionUtil.getParentExecutionId(superExecutionId);

                //上级节点的唯一节点id
                Object parentNodeUniqueIdObj = runtimeService.getVariable(parentExecutionId, NODE_UNIQUE_ID);

                Assert.notBlank(Convert.toStr(parentNodeUniqueIdObj));


                processInstanceRecordParamDto.setParentProcessNodeUniqueId(Convert.toStr(parentNodeUniqueIdObj));
            } else if (MapUtil.getBool(variables, IS_ASYNC_SUB_PROCESS, false)) {
                //异步子流程

                processInstanceRecordParamDto.setParentProcessNodeUniqueId(MapUtil.getStr(variables,
                        PARENT_PROCESS_INSTANCE_NODE_UNIQUE_ID));
            }
            BizHttpUtil.processStartEvent(processInstanceRecordParamDto, tenantId);
        }
        {
            //判断前置事件
            if (flowSettingDto != null) {
                HttpSetting frontNotify = flowSettingDto.getFrontNotify();
                if (frontNotify != null && frontNotify.getEnable()) {

                    String result = HttpUtil.flowExtensionHttpRequest(
                            new HttpUtil.ExtensionHttpRequestParams(frontNotify, variables, flowId, processInstanceId, null, Dict.create().set(STARTER_USER, startUserId), tenantId, null, null, FlowUtil.getBizDefineUniqueId(variables), parentProcessInstanceId, null));


                    if (CharSequenceUtil.isNotBlank(result)) {
                        Map<String, Object> resultMap = JsonUtil.parseObject(result, new JsonUtil.TypeReference<R<Map<String, Object>>>() {
                        }).checkOk();
                        List<HttpSettingData> resultSetting = frontNotify.getResult();
                        for (HttpSettingData httpSettingData : resultSetting) {

                            BeanPath beanPath = new BeanPath(httpSettingData.getField());
                            Object o = beanPath.get(resultMap);


                            execution.setVariable(httpSettingData.getValue(), o);
                        }
                    }

                }
            }
        }

    }


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.PROCESS_STARTED.toString());

    }
}

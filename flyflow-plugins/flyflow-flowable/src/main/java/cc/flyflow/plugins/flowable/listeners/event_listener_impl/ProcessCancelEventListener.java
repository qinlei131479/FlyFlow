package cc.flyflow.plugins.flowable.listeners.event_listener_impl;

import cc.flyflow.plugins.flowable.listeners.EventListenerStrategy;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.dto.FlowSettingDto;
import cc.flyflow.outer.api.dto.ProcessInstanceParamDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.APPROVE_RESULT;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.PARENT_PROCESS_INSTANCE_ID;

/**
 * 流程取消了
 *
 * @author: xiaoge
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class ProcessCancelEventListener implements EventListenerStrategy, InitializingBean {

    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {

        //流程开完成
        org.flowable.engine.delegate.event.impl.FlowableProcessCancelledEventImpl e = (org.flowable.engine.delegate.event.impl.FlowableProcessCancelledEventImpl) event;
        DelegateExecution execution = e.getExecution();
        String tenantId = execution.getTenantId();

        String processInstanceId = e.getProcessInstanceId();

        String processDefinitionId = e.getProcessDefinitionId();
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        Map<String, Object> variables = runtimeService.getVariables(processInstanceId);


        //结果
        Integer finalResult = execution.getVariable(CharSequenceUtil.format("{}_{}", flowId, APPROVE_RESULT), Integer.class);


        ProcessInstanceParamDto processInstanceParamDto = new ProcessInstanceParamDto();
        processInstanceParamDto.setProcessInstanceId(processInstanceId);
        processInstanceParamDto.setCancel(true);
        processInstanceParamDto.setResult(finalResult);
        processInstanceParamDto.setFlowId(flowId);
        processInstanceParamDto.setParamMap(variables);
        processInstanceParamDto.setTenantId(tenantId);
        BizHttpUtil.processEndEvent(processInstanceParamDto, tenantId);
        {

            {
                //判断后置事件
                FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(flowId, tenantId).getData();
                if (flowSettingDto != null) {
                    HttpSetting backNotify = flowSettingDto.getBackNotify();
                    if (backNotify != null && backNotify.getEnable()) {

                        String result = HttpUtil.flowExtensionHttpRequest(
                                new HttpUtil.ExtensionHttpRequestParams(backNotify, variables, flowId, processInstanceId, processInstanceParamDto.getCancel(), null, tenantId, null, null, FlowUtil.getBizDefineUniqueId(variables), MapUtil.getStr(variables, PARENT_PROCESS_INSTANCE_ID), null));


                        if (CharSequenceUtil.isNotBlank(result)) {
                            Map<String, Object> resultMap = JsonUtil.parseObject(result, new JsonUtil.TypeReference<R<Map<String, Object>>>() {
                            }).checkOk();
                            List<HttpSettingData> resultSetting = backNotify.getResult();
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


    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.PROCESS_CANCELLED.toString());

    }
}

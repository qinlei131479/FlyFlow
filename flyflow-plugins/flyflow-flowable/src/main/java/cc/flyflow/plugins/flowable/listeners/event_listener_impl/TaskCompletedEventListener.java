package cc.flyflow.plugins.flowable.listeners.event_listener_impl;

import cc.flyflow.plugins.flowable.listeners.EventListenerStrategy;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.ApproveNode;
import cc.flyflow.inner.api.dto.node.GroupApproveNode;
import cc.flyflow.inner.api.dto.node.HandleNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Listener;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.ProcessInstanceAssignUserRecordParamDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEntityEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 任务完成
 *
 * @author: xiaoge
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class TaskCompletedEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {

        TaskService taskService = SpringUtil.getBean(TaskService.class);
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        //任务完成
        FlowableEntityEvent flowableEntityEvent = (FlowableEntityEvent) event;
        TaskEntityImpl task = (TaskEntityImpl) flowableEntityEvent.getEntity();
        //执行人id
        String assignee = task.getAssignee();

        //nodeid
        String taskDefinitionKey = task.getTaskDefinitionKey();


        //实例id
        String processInstanceId = task.getProcessInstanceId();

        String processDefinitionId = task.getProcessDefinitionId();
        //流程id
        String tenantId = task.getTenantId();
        Map<String, Object> variables = taskService.getVariables(task.getId());

        String processTenantId = MapUtil.getStr(variables, FlyFlowConstant.VariableKey.PROCESS_TENANT_ID, tenantId);

        String flowId = FlowableUtils.getFlowId(processDefinitionId, processTenantId);
        ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto = new ProcessInstanceAssignUserRecordParamDto();
        processInstanceAssignUserRecordParamDto.setFlowId(flowId);
        processInstanceAssignUserRecordParamDto.setProcessInstanceId(processInstanceId);
        processInstanceAssignUserRecordParamDto.setData(JsonUtil.toJSONString(variables));
        processInstanceAssignUserRecordParamDto.setLocalData(JsonUtil.toJSONString(taskService.getVariablesLocal(task.getId())));
        processInstanceAssignUserRecordParamDto.setNodeId(taskDefinitionKey);
        processInstanceAssignUserRecordParamDto.setUserId((assignee));
        processInstanceAssignUserRecordParamDto.setTaskId(task.getId());
        processInstanceAssignUserRecordParamDto.setNodeName(task.getName());


        String taskType = task.getVariableLocal(FlyFlowConstant.VariableKey.TASK_TYPE, String.class);
        processInstanceAssignUserRecordParamDto.setTaskType(taskType);


        processInstanceAssignUserRecordParamDto.setTenantId(tenantId);
        processInstanceAssignUserRecordParamDto.setProcessTenantId(processTenantId);

        //审批结果
        //true同意  false拒绝
        Object approveResult = runtimeService.getVariableLocal(task.getExecutionId(),
                FlyFlowConstant.VariableKey.APPROVE_RESULT);

        //判断下 如果是自动完成的 不处理
        Object autoCompleteObj = runtimeService.getVariableLocal(task.getExecutionId(),
                FlyFlowConstant.VariableKey.AUTO_COMPLETE_TASK);
        processInstanceAssignUserRecordParamDto.setAuto(Convert.toBool(autoCompleteObj, false));

        //节点唯一id
        Object nodeUniqueIdObj = runtimeService.getVariable(task.getExecutionId(),
                FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);

        Object mainNodeUniqueIdObj = runtimeService.getVariable(task.getExecutionId(),
                FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);

        processInstanceAssignUserRecordParamDto.setNodeUniqueId(Convert.toStr(nodeUniqueIdObj));
        processInstanceAssignUserRecordParamDto.setMainNodeUniqueId(Convert.toStr(mainNodeUniqueIdObj));
        BizHttpUtil.taskCompletedEvent(processInstanceAssignUserRecordParamDto, tenantId);


        String mainNodeId = FlowableUtils.getNodeIdFromExtension(task.getProcessInstanceId(), taskDefinitionKey);


        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, processTenantId);
        Listener listener = null;
        if (node instanceof ApproveNode approveNode) {
            listener = approveNode.getListener();
        }
        if (node instanceof GroupApproveNode groupApproveNode) {
            listener = groupApproveNode.getListener();
        }
        if (node instanceof HandleNode handleNode) {
            listener = handleNode.getListener();
        }
        //任务监听器


        if (listener != null) {
            HttpSetting complete = listener.getComplete();
            if (complete != null) {
                Boolean enable = complete.getEnable();
                if (enable) {
                    Dict set = Dict.create()
                            .set("userId", assignee)
                            .set("nodeId", mainNodeId)
                            .set("taskType", taskType)
                            //是否自动完成
                            .set("autoComplete", processInstanceAssignUserRecordParamDto.getAuto())
                            //true同意  false拒绝
                            .set("approveResult", approveResult)
                            .set("taskId", task.getId());
                    String s = HttpUtil.flowExtensionHttpRequest(
                            new HttpUtil.ExtensionHttpRequestParams(complete, variables, flowId, processInstanceId,
                                    null, set, tenantId, mainNodeId, null, null,
                                    null, Convert.toStr(mainNodeUniqueIdObj)));
                    if (CharSequenceUtil.isNotBlank(s)) {
                        R<Object> r = JsonUtil.parseObject(s, new JsonUtil.TypeReference<>(){});
                        assert r != null;
                        if (!r.isOk()) {
                            throw new BusinessException(r.getMsg());
                        }

                        List<HttpSettingData> resultSetting = complete.getResult();
                        if (resultSetting != null) {
                            for (HttpSettingData httpSettingData : resultSetting) {
                                String value = httpSettingData.getValue();

                                BeanPath beanPath = new BeanPath(httpSettingData.getField());
                                Object o = beanPath.get(r.getData());
                                runtimeService.setVariable(processInstanceId, value, o);

                            }
                        }


                    }
                }
            }
        }

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.TASK_COMPLETED.toString());

    }
}

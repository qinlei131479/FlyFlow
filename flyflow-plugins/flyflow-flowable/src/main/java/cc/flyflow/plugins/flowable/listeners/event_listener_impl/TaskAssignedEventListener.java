package cc.flyflow.plugins.flowable.listeners.event_listener_impl;

import cc.flyflow.plugins.flowable.listeners.EventListenerStrategy;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.ExecutionUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.ApproveNode;
import cc.flyflow.inner.api.dto.node.GroupApproveNode;
import cc.flyflow.inner.api.dto.node.HandleNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Listener;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.MessageTypeEnum;
import cc.flyflow.outer.api.dto.ProcessInstanceAssignUserRecordParamDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEntityEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.CROSS_ASSIGNEE_SPLIT_SYMBOL;

/**
 * 任务被设置执行人了
 *
 * @author: xiaoge
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class TaskAssignedEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {


        //任务被指派了人员
        FlowableEntityEvent flowableEntityEvent = (FlowableEntityEvent) event;


        TaskEntityImpl task = (TaskEntityImpl) flowableEntityEvent.getEntity();
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);


        //执行人id
        String assignee = task.getAssignee();

        // 最终租户id和执行人id 因为跨租户的中间用冒号分隔的
        String taskTenantId = task.getTenantId();
        String taskAssgnee = assignee;


        //跨租户的 要分开
        if (CharSequenceUtil.contains(assignee, CROSS_ASSIGNEE_SPLIT_SYMBOL)) {
            return;
        }


        //实例id
        String processInstanceId = task.getProcessInstanceId();
        String executionId = task.getExecutionId();

        //查询父级执行id
        String parentExecutionId = ExecutionUtil.getParentExecutionId(executionId);
        //nodeid
        String activityId = task.getTaskDefinitionKey();
        String mainNodeId = FlowableUtils.getNodeIdFromExtension(processInstanceId, activityId);


        String processDefinitionId = task.getProcessDefinitionId();
        //流程的租户id
        String processTenantId = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).singleResult().getTenantId();

        //流程id
        String flowId = FlowableUtils.getFlowId(processDefinitionId, processTenantId);
        ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto = new ProcessInstanceAssignUserRecordParamDto();
        processInstanceAssignUserRecordParamDto.setFlowId(flowId);
        processInstanceAssignUserRecordParamDto.setProcessInstanceId(processInstanceId);
        processInstanceAssignUserRecordParamDto.setMainNodeId(mainNodeId);
        processInstanceAssignUserRecordParamDto.setNodeId(activityId);
        processInstanceAssignUserRecordParamDto.setNodeUniqueId((String) runtimeService.getVariableLocal(parentExecutionId, FlyFlowConstant.VariableKey.NODE_UNIQUE_ID));
        processInstanceAssignUserRecordParamDto.setMainNodeUniqueId((String) runtimeService.getVariableLocal(parentExecutionId, FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID));
        processInstanceAssignUserRecordParamDto.setUserId((taskAssgnee));
        processInstanceAssignUserRecordParamDto.setTaskId(task.getId());
        processInstanceAssignUserRecordParamDto.setNodeName(task.getName());


        String taskType = task.getVariableLocal(FlyFlowConstant.VariableKey.TASK_TYPE, String.class);

        processInstanceAssignUserRecordParamDto.setTaskType(taskType);
        processInstanceAssignUserRecordParamDto.setTenantId(taskTenantId);
        processInstanceAssignUserRecordParamDto.setProcessTenantId(processTenantId);
        processInstanceAssignUserRecordParamDto.setDueDate(task.getDueDate());

        BizHttpUtil.createTaskEvent(processInstanceAssignUserRecordParamDto, taskTenantId);


        //待办消息

        //任务被创建了


        Map<String, Object> variables = task.getVariables();


        String taskId = task.getId();
        MessageDto messageDto = MessageDto.builder()
                .userId(taskAssgnee)
                .flowId(flowId)
                .processInstanceId(processInstanceId)


                .bizUniqueId(taskId)
                .tenantId(taskTenantId)
                .processTenantId(processTenantId)
                .param(JsonUtil.toJSONString(variables))

                .type(MessageTypeEnum.TODO_TASK.getValue())
                .readed(false).build();
        BizHttpUtil.sendMessage(messageDto, taskTenantId);

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, processTenantId);


        Listener listener = null;
        if (node instanceof ApproveNode approveNode) {
            listener = approveNode.getListener();
        }
        if (node instanceof HandleNode handleNode) {
            listener = handleNode.getListener();
        }
        if (node instanceof GroupApproveNode groupApproveNode) {
            listener = groupApproveNode.getListener();
        }

        //任务监听器
        if (listener != null) {
            HttpSetting assign = listener.getAssign();
            if (assign != null) {
                Boolean enable = assign.getEnable();
                if (enable) {
                    Dict set = Dict.create()
                            .set("userId", assignee)
                            .set("nodeId", mainNodeId)
                            .set("taskId", taskId);

                    //节点唯一id
                    Object mainNodeUniqueIdObj = variables.get(FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);

                    String s = HttpUtil.flowExtensionHttpRequest(
                            new HttpUtil.ExtensionHttpRequestParams(assign, variables, flowId, processInstanceId, null, set, taskTenantId, mainNodeId, null, null, null, Convert.toStr(mainNodeUniqueIdObj)));
                    if (CharSequenceUtil.isNotBlank(s)) {
                        R<Object> r = JsonUtil.parseObject(s, new JsonUtil.TypeReference<>(){});

                        assert r != null;
                        if (!r.isOk()) {
                            throw new BusinessException(r.getMsg());
                        }
                        List<HttpSettingData> resultSetting = assign.getResult();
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
        afterPropertiesSet(FlowableEngineEventType.TASK_ASSIGNED.toString());

    }
}

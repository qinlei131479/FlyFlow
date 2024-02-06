package com.cxygzl.core.listeners.event_listener_impl;

import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import com.cxygzl.common.constants.MessageTypeEnum;
import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.dto.ProcessInstanceAssignUserRecordParamDto;
import com.cxygzl.common.dto.flow.HttpSetting;
import com.cxygzl.common.dto.flow.Listener;
import com.cxygzl.common.dto.flow.Node;
import com.cxygzl.common.dto.flow.NodeUser;
import com.cxygzl.common.dto.third.MessageDto;
import com.cxygzl.common.utils.HttpUtil;
import com.cxygzl.common.utils.JsonUtil;
import com.cxygzl.core.listeners.EventListenerStrategy;
import com.cxygzl.core.node.NodeDataStoreFactory;
import com.cxygzl.core.utils.BizHttpUtil;
import com.cxygzl.core.utils.FlowableUtils;
import com.cxygzl.core.utils.NodeUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEntityEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.task.service.impl.persistence.entity.TaskEntity;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 任务被设置执行人了
 * @author Huijun Zhao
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


            //执行人id
            String assignee = task.getAssignee();
            //任务拥有者
            String owner = task.getOwner();
            //
            String delegationStateString = task.getDelegationStateString();


            //nodeid
            String nodeId = task.getTaskDefinitionKey();

            //实例id
            String processInstanceId = task.getProcessInstanceId();

            String processDefinitionId = task.getProcessDefinitionId();
            //流程id
            String flowId = com.cxygzl.core.utils.NodeUtil.getFlowId(processDefinitionId, task.getTenantId());
            ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto = new ProcessInstanceAssignUserRecordParamDto();
            processInstanceAssignUserRecordParamDto.setFlowId(flowId);
            processInstanceAssignUserRecordParamDto.setProcessInstanceId(processInstanceId);
            //  processNodeRecordAssignUserParamDto.setParentExecutionId();
//        processNodeRecordAssignUserParamDto.setData();
            processInstanceAssignUserRecordParamDto.setNodeId(nodeId);
            processInstanceAssignUserRecordParamDto.setUserId((assignee));
            processInstanceAssignUserRecordParamDto.setTaskId(task.getId());
            processInstanceAssignUserRecordParamDto.setNodeName(task.getName());


            processInstanceAssignUserRecordParamDto.setFlowUniqueId(NodeUtil.getFlowUniqueId(nodeId,flowId,
                    processInstanceId,task.getTenantId() ));


            String taskType = task.getVariableLocal(ProcessInstanceConstant.VariableKey.TASK_TYPE, String.class);

            processInstanceAssignUserRecordParamDto.setTaskType(taskType);
            processInstanceAssignUserRecordParamDto.setExecutionId(task.getExecutionId());
            processInstanceAssignUserRecordParamDto.setTenantId(task.getTenantId());



            BizHttpUtil.startAssignUser(processInstanceAssignUserRecordParamDto);



            //待办消息

            //任务被创建了

            TaskEntity taskEntity = (TaskEntity) flowableEntityEvent.getEntity();




            Map<String, Object> variables = taskEntity.getVariables();

            //发起人
            Object rootUserObj = variables.get(ProcessInstanceConstant.VariableKey.STARTER);
            NodeUser rootUser = JsonUtil.parseArray(JsonUtil.toJSONString(rootUserObj), NodeUser.class).get(0);

            //获取流程名称
            String flowName = FlowableUtils.getFlowName(processDefinitionId);


            String taskId = taskEntity.getId();
        String tenantId = taskEntity.getTenantId();
        MessageDto messageDto = MessageDto.builder()
                    .userId(assignee)
                    .flowId(flowId)
                    .processInstanceId(processInstanceId)

                    .title("您有一条待办任务")
                    .content(StrUtil.format("[{}]提交的任务[{}]需要您来处理，请及时查看",rootUser.getName(),
                           flowName))
                    .bizUniqueId(taskId)
                    .tenantId(tenantId)
                    .param(JsonUtil.toJSONString(variables))

                    .type(MessageTypeEnum.TODO_TASK.getType())
                    .readed(false).build();
            BizHttpUtil.saveMessage(messageDto);

        Node node = NodeDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);

        {
            //任务监听器

            Listener listener = node.getListener();
            if(listener!=null){
                HttpSetting assign = listener.getAssign();
                if(assign!=null){
                    Boolean enable = assign.getEnable();
                    if(enable){
                        Dict set = Dict.create()
                                .set("userId", assignee)
                                .set("nodeId", nodeId)
                                .set("taskId", taskId);
                        HttpUtil.flowExtenstionHttpRequest(assign,variables,flowId,processInstanceId,null,null,
                                set,
                                tenantId);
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

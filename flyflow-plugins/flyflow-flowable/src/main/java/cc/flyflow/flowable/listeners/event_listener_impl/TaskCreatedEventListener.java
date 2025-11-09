package cc.flyflow.flowable.listeners.event_listener_impl;

import cc.flyflow.flowable.listeners.EventListenerStrategy;
import cc.flyflow.flowable.node.AssignUserStrategyFactory;
import cc.flyflow.flowable.param.ParamDataStoreFactory;
import cc.flyflow.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.inner.api.dto.node.ClaimNode;
import cc.flyflow.inner.api.dto.node.Node;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowElement;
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

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.NODE_UNIQUE_ID;

/**
 * 任务创建了
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class TaskCreatedEventListener implements EventListenerStrategy, InitializingBean {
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


        //nodeid
        String activityId = task.getTaskDefinitionKey();

        //实例id
        String processInstanceId = task.getProcessInstanceId();

        String processDefinitionId = task.getProcessDefinitionId();
        //任务的租户id
        String tenantId = task.getTenantId();
        //流程的租户id
        String processTenantId = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).singleResult().getTenantId();


        //任务所属流程的租户id
        ParamDataStoreFactory.getInstance().saveAll(FlyFlowConstant.VariableKey.TASK_PROCESS_TENANT_ID, task.getId(), processTenantId, processTenantId);
        //任务租户id
        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TENANT_ID, tenantId);
        //设置流程租户id
        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.PROCESS_TENANT_ID,
                processTenantId
        );
        String nodeUniqueId = taskService.getVariable(task.getId(), NODE_UNIQUE_ID, String.class);
        String mainNodeUniqueId = taskService.getVariable(task.getId(), MAIN_NODE_UNIQUE_ID, String.class);

        //设置节点唯一id
        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.NODE_UNIQUE_ID,
                nodeUniqueId
        );
        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID,
                mainNodeUniqueId
        );


        String flowId = FlowableUtils.getFlowId(processDefinitionId, processTenantId);

        FlowElement flowNode = FlowableUtils.getFlowNode(processInstanceId, activityId);
        String mainNodeId = FlowableUtils.getNodeIdFromExtension(flowNode);

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, processTenantId);
        if (node != null) {
            taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.NODE_TYPE, node.getType());
        }

        //发起人
        String rootUserId = FlowUtil.getStartUserId(task.getVariables());

        if (node instanceof ClaimNode claimNode) {
            //监听器
            Map<String, Object> variables = task.getVariables();

            Integer assignedType = claimNode.getAssignedType();

            List<String> userIdList = AssignUserStrategyFactory.getUserIdList((SuperUserNode) node, rootUserId,
                    variables, processTenantId, assignedType, processInstanceId, flowId, mainNodeId);


            for (String s : userIdList) {
                taskService.addCandidateUser(task.getId(), s);
            }
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.TASK_CREATED.toString());

    }
}

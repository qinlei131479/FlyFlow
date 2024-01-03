package com.cxygzl.core.listeners;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.flow.Nobody;
import com.cxygzl.common.dto.flow.Node;
import com.cxygzl.common.dto.flow.NodeUser;
import com.cxygzl.core.node.NodeDataStoreFactory;
import com.cxygzl.core.utils.BizHttpUtil;
import com.cxygzl.core.utils.NodeUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;

/**
 * 审批节点
 */
@Slf4j
public class ApprovalCreateListener implements TaskListener {
    @Override
    public void notify(DelegateTask delegateTask) {

        TaskService taskService = SpringUtil.getBean(TaskService.class);


        String assignee = delegateTask.getAssignee();
        String name = delegateTask.getName();
        log.info("审批人创建了 任务{}-执行人:{}", name, assignee);
        String processInstanceId = delegateTask.getProcessInstanceId();
        org.flowable.task.service.impl.persistence.entity.TaskEntityImpl taskEntity = (TaskEntityImpl) delegateTask;


        String tenantId = taskEntity.getTenantId();

        String nodeId = taskEntity.getTaskDefinitionKey();
        String processDefinitionId = taskEntity.getProcessDefinitionId();
        //流程id
        String flowId = NodeUtil.getFlowId(processDefinitionId, tenantId);

        //设置流程唯一id
        taskService.setVariableLocal(taskEntity.getId(),ProcessInstanceConstant.VariableKey.FLOW_UNIQUE_ID,
               NodeUtil.getFlowUniqueId(nodeId,flowId,processInstanceId,delegateTask.getTenantId() )
        );


        if (StrUtil.isBlank(assignee) || StrUtil.equals(ProcessInstanceConstant.DEFAULT_EMPTY_ASSIGN, assignee)) {


            Node node = NodeDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);

            Nobody nobody = node.getNobody();

            String handler = nobody.getHandler();
            if (StrUtil.equals(handler, ProcessInstanceConstant.USER_TASK_NOBODY_HANDLER_TO_PASS)) {
                //直接通过

                RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
                runtimeService.setVariableLocal(taskEntity.getExecutionId(),ProcessInstanceConstant.VariableKey.APPROVE_RESULT, true);
                runtimeService.setVariableLocal(taskEntity.getExecutionId(),
                        ProcessInstanceConstant.VariableKey.AUTO_COMPLETE_TASK, true);
                taskService.complete(taskEntity.getId());
            }
            if (StrUtil.equals(handler, ProcessInstanceConstant.USER_TASK_NOBODY_HANDLER_TO_ADMIN)) {
                //指派给管理员

                R<String> longR  = BizHttpUtil.queryProcessAdmin(flowId, taskEntity.getTenantId());

                String adminId = longR.getData();


                taskService.setAssignee(taskEntity.getId(), String.valueOf(adminId));
            }
            if (StrUtil.equals(handler, ProcessInstanceConstant.USER_TASK_NOBODY_HANDLER_TO_USER)) {
                //指定用户

                NodeUser nodeUser = nobody.getAssignedUser().get(0);


                taskService.setAssignee(taskEntity.getId(), nodeUser.getId());
            }
            if (StrUtil.equals(handler, ProcessInstanceConstant.USER_TASK_NOBODY_HANDLER_TO_REFUSE)) {
                //自动拒绝
                RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
                runtimeService.setVariableLocal(taskEntity.getExecutionId(),ProcessInstanceConstant.VariableKey.APPROVE_RESULT, false);
                runtimeService.setVariableLocal(taskEntity.getExecutionId(),
                        ProcessInstanceConstant.VariableKey.AUTO_COMPLETE_TASK, true);
                taskService.complete(taskEntity.getId());


            }

        }

    }
}

package com.cxygzl.core.listeners;

import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.flow.*;
import com.cxygzl.common.utils.HttpUtil;
import com.cxygzl.core.node.NodeDataStoreFactory;
import com.cxygzl.core.utils.BizHttpUtil;
import com.cxygzl.core.utils.FlowableUtils;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;

import java.util.Map;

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
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        //设置流程唯一id
        String taskId = taskEntity.getId();
        taskService.setVariableLocal(taskId, ProcessInstanceConstant.VariableKey.FLOW_UNIQUE_ID,
                FlowableUtils.getFlowUniqueId(nodeId, flowId, processInstanceId, delegateTask.getTenantId())
        );
        Node node = NodeDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);

        //所有的变量
        Map<String, Object> variables = taskService.getVariables(taskId);

        //任务创建了
        Listener listener = node.getListener();
        if (listener != null && (!StrUtil.equals(ProcessInstanceConstant.DEFAULT_EMPTY_ASSIGN, assignee))) {
            HttpSetting create = listener.getCreate();
            if (create != null) {
                Boolean enable = create.getEnable();
                if (enable) {
                    Dict set = Dict.create()
                            .set("userId", assignee)
                            .set("nodeId", nodeId)
                            .set("taskId", taskId);
                    HttpUtil.flowExtenstionHttpRequest(create, variables, flowId, processInstanceId, null, null,
                            set,
                            tenantId);
                }
            }
        }

        if (StrUtil.isBlank(assignee) || StrUtil.equals(ProcessInstanceConstant.DEFAULT_EMPTY_ASSIGN, assignee)) {


            Nobody nobody = node.getNobody();

            String handler = nobody.getHandler();
            if (StrUtil.equals(handler, ProcessInstanceConstant.USER_TASK_NOBODY_HANDLER_TO_PASS)) {
                //直接通过

                RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
                runtimeService.setVariableLocal(taskEntity.getExecutionId(), ProcessInstanceConstant.VariableKey.APPROVE_RESULT, true);
                runtimeService.setVariableLocal(taskEntity.getExecutionId(),
                        ProcessInstanceConstant.VariableKey.AUTO_COMPLETE_TASK, true);
                taskService.complete(taskId);
            }
            if (StrUtil.equals(handler, ProcessInstanceConstant.USER_TASK_NOBODY_HANDLER_TO_ADMIN)) {
                //指派给管理员

                R<String> longR = BizHttpUtil.queryProcessAdmin(flowId, taskEntity.getTenantId());

                String adminId = longR.getData();


                taskService.setAssignee(taskId, String.valueOf(adminId));
            }
            if (StrUtil.equals(handler, ProcessInstanceConstant.USER_TASK_NOBODY_HANDLER_TO_USER)) {
                //指定用户

                NodeUser nodeUser = nobody.getAssignedUser().get(0);


                taskService.setAssignee(taskId, nodeUser.getId());
            }
            if (StrUtil.equals(handler, ProcessInstanceConstant.USER_TASK_NOBODY_HANDLER_TO_REFUSE)) {
                //自动拒绝
                RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
                runtimeService.setVariableLocal(taskEntity.getExecutionId(), ProcessInstanceConstant.VariableKey.APPROVE_RESULT, false);
                runtimeService.setVariableLocal(taskEntity.getExecutionId(),
                        ProcessInstanceConstant.VariableKey.AUTO_COMPLETE_TASK, true);
                taskService.complete(taskId);


            }

        }

    }
}

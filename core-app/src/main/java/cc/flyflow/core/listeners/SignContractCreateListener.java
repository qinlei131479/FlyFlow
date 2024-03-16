package cc.flyflow.core.listeners;

import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.extra.spring.SpringUtil;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.TaskService;
import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;

/**
 * 签署合同节点
 */
@Slf4j
public class SignContractCreateListener implements TaskListener {
    @Override
    public void notify(DelegateTask delegateTask) {

        TaskService taskService = SpringUtil.getBean(TaskService.class);


        String assignee = delegateTask.getAssignee();
        String name = delegateTask.getName();
        log.info("签署合同创建了 任务{}-执行人:{}", name, assignee);
        String processInstanceId = delegateTask.getProcessInstanceId();
        TaskEntityImpl taskEntity = (TaskEntityImpl) delegateTask;


        String tenantId = delegateTask.getTenantId();
        String nodeId = taskEntity.getTaskDefinitionKey();
        String processDefinitionId = taskEntity.getProcessDefinitionId();
        //流程id
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        //设置流程唯一id
        taskService.setVariableLocal(taskEntity.getId(), ProcessInstanceConstant.VariableKey.FLOW_UNIQUE_ID,
                FlowableUtils.getFlowUniqueId(nodeId,flowId,processInstanceId, tenantId));




    }
}

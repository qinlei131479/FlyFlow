package cc.flyflow.core.listeners;

import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.ExecutionUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.request.contract.SignContractTaskParam;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cn.hutool.core.convert.Convert;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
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
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);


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
//        taskService.setVariableLocal(taskEntity.getId(), FlyFlowConstant.VariableKey.FLOW_UNIQUE_ID,
//                FlowableUtils.getFlowUniqueId(nodeId, flowId, processInstanceId, tenantId));


        //上级执行id
        String parentExecutionId = ExecutionUtil.getParentExecutionId(delegateTask.getExecutionId());
        //节点唯一id
        String nodeUniqueId = Convert.toStr(runtimeService.getVariableLocal(parentExecutionId, FlyFlowConstant.VariableKey.NODE_UNIQUE_ID));
        //记录合同执行人 并返回盖章类型
        SignContractTaskParam signContractTaskParam = new SignContractTaskParam();
        signContractTaskParam.setTaskId(taskEntity.getId());
        signContractTaskParam.setUserId(assignee);
        signContractTaskParam.setProcessInstanceId(processInstanceId);
        signContractTaskParam.setNodeUniqueId(nodeUniqueId);

        String i = BizHttpUtil.saveSignContractTaskDataAndReturnSealType(signContractTaskParam, tenantId);
        //设置签署印章类型
        taskService.setVariableLocal(taskEntity.getId(), FlyFlowConstant.VariableKey.SIGN_CONTRACT_TASK_SEAL_TYPE, i);

    }
}

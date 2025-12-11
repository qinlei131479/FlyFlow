package cc.flyflow.plugins.flowable.servicetask;

import cc.flyflow.plugins.flowable.servicetask.ext.ManualServiceTask;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.inner.api.dto.request.core.SignContractFinishedParam;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

/**
 * 审批任务处理器--java服务任务
 * @author: xiaoge
 */
@Slf4j
public class SignContractServiceTask extends ManualServiceTask {


    /**
     * 执行 业务
     *
     * @param execution  执行对象
     * @param mainNodeId  业务节点id
     * @param activityId 当前节点id
     */
    @Override
    public void executeTask(DelegateExecution execution, String mainNodeId, String activityId) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        String tenantId = entity.getTenantId();



        //记录下签署的合同

        SignContractFinishedParam param = new SignContractFinishedParam();
        param.setProcessInstanceId(processInstanceId);
        param.setFlowId(flowId);
        param.setNodeId(mainNodeId);

        BizHttpUtil.signContractFinishedEvent(param, tenantId);
    }


}

package cc.flyflow.plugins.flowable.servicetask.ext;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.flowable.bpmn.model.ServiceTask;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.NODE_JUMP_KEY;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.REJECT_PASS_AUTO_BACK_KEY;

/**
 * @className: ManualServiceTask
 * @author: xiaoge
 * @date: 2025/9/30 14:57
 * @Version: 1.0
 * @description:
 */
public abstract class ManualServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeIdAtServiceTask = entity.getActivityId();

        String processInstanceId = entity.getProcessInstanceId();


        ServiceTask currentFlowElement = (ServiceTask) entity.getCurrentFlowElement();
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);


        String mainNodeId = FlowableUtils.getNodeIdFromExtension(currentFlowElement);
        String mainNodeUniqueId = (String) runtimeService.getVariableLocal(execution.getId(), FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);

        executeTask(execution, mainNodeId, nodeIdAtServiceTask);
        //审批通过自动跳转节点
        String autoJumpBackNodeId = execution.getVariable(CharSequenceUtil.format(REJECT_PASS_AUTO_BACK_KEY, mainNodeUniqueId), String.class);

        //审批通过  跳回到原节点
        if (CharSequenceUtil.isNotBlank(autoJumpBackNodeId) && allowJumBack(execution, mainNodeId, nodeIdAtServiceTask)) {
            execution.setVariable(CharSequenceUtil.format(NODE_JUMP_KEY, autoJumpBackNodeId), mainNodeId);
            //删除自动跳回节点
            execution.removeVariable(CharSequenceUtil.format(REJECT_PASS_AUTO_BACK_KEY, mainNodeUniqueId));
            runtimeService.createChangeActivityStateBuilder()
                    .processInstanceId(processInstanceId)
                    .moveActivityIdTo(nodeIdAtServiceTask, autoJumpBackNodeId)
                    .changeState();
        }


    }

    /**
     * 执行 业务
     *
     * @param execution  执行对象
     * @param mainNodeId  业务节点id
     * @param activityId 当前节点id
     */
    public abstract void executeTask(DelegateExecution execution, String mainNodeId, String activityId);

    /**
     * 是否运行跳回
     *
     * @param execution  执行对象
     * @param mainNodeId  业务节点id
     * @param activityId 当前节点id
     */
    public boolean allowJumBack(DelegateExecution execution, String mainNodeId, String activityId) {
        return true;
    }
}

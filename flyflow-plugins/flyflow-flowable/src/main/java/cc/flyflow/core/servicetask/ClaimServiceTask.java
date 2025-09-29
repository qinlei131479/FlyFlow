package cc.flyflow.core.servicetask;

import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.ServiceTask;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.NODE_JUMP_KEY;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.REJECT_PASS_AUTO_BACK_KEY;

/**
 * 抢单任务处理器--java服务任务
 */
@Slf4j
public class ClaimServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeIdAtServiceTask = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        ServiceTask currentFlowElement = (ServiceTask) entity.getCurrentFlowElement();


        String nodeId = FlowableUtils.getNodeIdFromExtension(currentFlowElement);


        //审批通过自动跳转节点
        String autoJumpBackNodeId = execution.getVariable(StrUtil.format(REJECT_PASS_AUTO_BACK_KEY,
                nodeId), String.class);


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        //删除自动跳回节点
        runtimeService.removeVariable(processInstanceId, StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, nodeId));


        {
            //审批通过

            if (StrUtil.isNotBlank(autoJumpBackNodeId)) {

                runtimeService.setVariable(execution.getId(), StrUtil.format(NODE_JUMP_KEY, autoJumpBackNodeId), nodeId);

                runtimeService.createChangeActivityStateBuilder()
                        .processInstanceId(processInstanceId)
                        .moveActivityIdTo(nodeIdAtServiceTask, autoJumpBackNodeId)
                        .changeState();
            }


        }


    }


}

package cc.flyflow.core.servicetask;

import cc.flyflow.common.constants.ApproveResultEnum;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.Refuse;
import cc.flyflow.common.dto.flow.node.ApproveNode;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.ServiceTask;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.*;

/**
 * 审批任务处理器--java服务任务
 */
@Slf4j
public class ApproveServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String nodeIdAtServiceTask = entity.getActivityId();
        String flowId = entity.getProcessDefinitionKey();
        String processInstanceId = entity.getProcessInstanceId();

        ServiceTask currentFlowElement = (ServiceTask) entity.getCurrentFlowElement();


        String nodeId = FlowableUtils.getNodeIdFromExtension(currentFlowElement);

        boolean isStartNode = StrUtil.startWith(nodeId, START_NODE);

        Integer result = execution.getVariable(StrUtil.format("{}_{}", nodeId, APPROVE_NODE_RESULT), Integer.class);

        //审批通过自动跳转节点
        String autoJumpBackNodeId = execution.getVariable(StrUtil.format(REJECT_PASS_AUTO_BACK_KEY,
                nodeId), String.class);

        log.info("审批服务任务 结果:{}  {} {} 自动跳到节点：{}", flowId, nodeIdAtServiceTask, result, autoJumpBackNodeId);

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        //删除自动跳回节点
        runtimeService.removeVariable(processInstanceId, StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, nodeId));


        //判断整体流程是通过还是拒绝
        if (result != null) {
            execution.setVariable(StrUtil.format("{}_{}", flowId, APPROVE_RESULT),
                    result);

        }

        if (isStartNode || (result != null && result == ApproveResultEnum.PASS.getValue().intValue())) {
            //审批通过

            if (StrUtil.isNotBlank(autoJumpBackNodeId)) {

                runtimeService.setVariable(execution.getId(), StrUtil.format(NODE_JUMP_KEY, autoJumpBackNodeId), nodeId);

                runtimeService.createChangeActivityStateBuilder()
                        .processInstanceId(processInstanceId)
                        .moveActivityIdTo(nodeIdAtServiceTask, autoJumpBackNodeId)
                        .changeState();
            }


        }
        if (result != null && result == ApproveResultEnum.REFUSE.getValue().intValue()) {
            //跳转
            String targetKey = FlyFlowConstant.VariableKey.END_NODE_ID;

            Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());
            if (node instanceof ApproveNode) {

                ApproveNode approveNode = (ApproveNode) node;

                Refuse refuse = approveNode.getRefuse();
                if (refuse != null) {
                    String handler = refuse.getHandler();
                    if (StrUtil.equals(handler, FlyFlowConstant.UserTaskRefuseHandler.TO_NODE)) {
                        targetKey = refuse.getNodeId();
                    }
                }
                if (StrUtil.equals(targetKey, START_NODE)) {
                    targetKey = StrUtil.format("{}_user_task", targetKey);
                    runtimeService.setVariable(execution.getId(),
                            FlyFlowConstant.VariableKey.REJECT_TO_STARTER_NODE, true);
                }


                if (!StrUtil.equals(END_NODE_ID, targetKey)) {
                    //不是结束节点的时候 再添加变量
                    runtimeService.setVariable(execution.getId(), StrUtil.format(NODE_JUMP_KEY, targetKey), nodeId);
                    //设置自动跳回节点
                    if (refuse.getJumpBack() != null && refuse.getJumpBack()) {
                        runtimeService.setVariable(execution.getId(), StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, targetKey), nodeId);
                    }


                }

                runtimeService.createChangeActivityStateBuilder()
                        .processInstanceId(processInstanceId)
                        .moveActivityIdTo(nodeIdAtServiceTask, targetKey)
                        .changeState();

            }
        }


    }


}

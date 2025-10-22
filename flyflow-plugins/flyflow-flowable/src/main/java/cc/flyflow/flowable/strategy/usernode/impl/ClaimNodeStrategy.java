package cc.flyflow.flowable.strategy.usernode.impl;

import cc.flyflow.flowable.node.AssignUserStrategyFactory;
import cc.flyflow.flowable.param.ParamDataStoreFactory;
import cc.flyflow.flowable.strategy.usernode.NodeStrategy;
import cc.flyflow.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.ClaimNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Nobody;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component("coreClaimNodeStrategy")
@Slf4j
public class ClaimNodeStrategy implements NodeStrategy, InitializingBean {


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.CLAIM.getValue());
    }

    /**
     * 返回执行人id列表
     *
     * @param execution
     * @return
     */
    @Override
    public List<String> resolveAssignee(DelegateExecution execution) {

        String tenantId = execution.getTenantId();
        String currentActivityId = execution.getCurrentActivityId();
        String processDefinitionId = execution.getProcessDefinitionId();
        String processInstanceId = execution.getProcessInstanceId();
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, currentActivityId, tenantId);
        ClaimNode claimNode = (ClaimNode) node;
        Map<String, Object> variables = execution.getVariables();

        //发起人
        String rootUserId = FlowUtil.getStartUserId(variables);


        Integer assignedType = claimNode.getAssignedType();

        List<String> userIdList = AssignUserStrategyFactory.getUserIdList(node, rootUserId,
                variables, tenantId, assignedType, processInstanceId, flowId);

        if (CollUtil.isEmpty(userIdList)) {
            //抢单人没有 直接指派
            List<String> nobodyUserIdList = FlowableUtils.handleNobodyAssign(claimNode.getNobody(), flowId,
                    tenantId, claimNode);
            if (CollUtil.isNotEmpty(nobodyUserIdList)) {

                return nobodyUserIdList;

            } else if (CharSequenceUtil.equals(claimNode.getNobody().getHandler(),
                    FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_PASS)) {
                return new ArrayList<>();
            }
        }


        List<String> assignList = new ArrayList<>();
        assignList.add(null);
        return assignList;
    }


    /**
     * 查询处理人为空的配置
     *
     * @param node 节点
     * @return
     */
    @Override
    public Nobody getNobody(Node node) {
        ClaimNode claimNode = (ClaimNode) node;
        return claimNode.getNobody();
    }


}

package cc.flyflow.plugins.flowable.strategy.usernode.impl;

import cc.flyflow.plugins.flowable.node.AssignUserStrategyFactory;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.strategy.usernode.NodeStrategy;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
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
     * @param uIdex
     * @return
     */
    @Override
    public List<String> resolveAssignee(DelegateExecution execution, Integer uIdex) {

        String tenantId = execution.getTenantId();
        String currentActivityId = execution.getCurrentActivityId();
        String processDefinitionId = execution.getProcessDefinitionId();
        String processInstanceId = execution.getProcessInstanceId();
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        String mainNodeId = FlowableUtils.getNodeIdFromExtension(processInstanceId, currentActivityId);

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, tenantId);
        SuperUserNode claimNode = (SuperUserNode) node;
        Map<String, Object> variables = execution.getVariables();

        //发起人
        String rootUserId = FlowUtil.getStartUserId(variables);


        Integer assignedType = claimNode.getAssignedType();

        List<String> userIdList = AssignUserStrategyFactory.getUserIdList(claimNode, rootUserId,
                variables, tenantId, assignedType, processInstanceId, flowId, mainNodeId);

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




}

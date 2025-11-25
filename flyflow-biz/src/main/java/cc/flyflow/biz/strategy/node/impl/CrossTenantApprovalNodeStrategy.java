package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author xiaoge
 */
@Component
@Slf4j
public class CrossTenantApprovalNodeStrategy implements NodeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.CROSS_TENANT_APPROVAL.getValue());
    }

    @Override
    public void handleNodeShow(Map<String, Object> paramMap, String mainNodeId,
                               String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList, String flowId, String tenantId, String processTenantId, String currentTaskId, String currentMainNodeIdOfTask, String currentNodeUniqueIdOfTask, String currentNodeIdOfTask, String currentMainNodeUniqueIdOfTask) {
        handleUserNode((SuperUserNode) node, nodeVo, selectUserNodeIdList, paramMap, processInstanceId,
                NodeTypeEnum.CROSS_TENANT_APPROVAL.getValue(), flowId, tenantId, processTenantId, mainNodeId, mainNodeId, node.getMainNodeUniqueId(), currentMainNodeIdOfTask);

    }
}

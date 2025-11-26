package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.dto.form.NodeUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 指定成员
 *
 * @author xiaoge
 */
@Component
@Slf4j
public class UserStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.USER);
    }

    /**
     * 处理评论显示
     *
     * @param node
     * @param processInstanceId
     * @param paramMap
     * @param flowId
     * @param tenantId
     * @param processTenantId
     * @param mainNodeId
     */
    @Override
    public List<NodeUser> handle(SuperUserNode superUserNode, String processInstanceId,
                                 Map<String, Object> paramMap, String flowId, String tenantId, String processTenantId, String mainNodeId) {
        //指定用户

        List<NodeUser> nodeUserList = superUserNode.getNodeUserList();
        nodeUserList.forEach(a -> a.setTenantId(processTenantId));
        return nodeUserList;

    }
}

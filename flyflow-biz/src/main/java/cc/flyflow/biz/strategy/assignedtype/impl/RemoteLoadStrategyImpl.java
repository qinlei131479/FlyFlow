package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 远程加载人员信息
 *
 * @author zhj
 */
@Component
@Slf4j
public class RemoteLoadStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.REMOTE_LOAD);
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
     */
    @Override
    public List<NodeUser> handle(Node node, String processInstanceId,
                                 Map<String, Object> paramMap, String flowId, String tenantId, String processTenantId) {

        SuperUserNode superUserNode = (SuperUserNode) node;

        HttpSetting remoteAssigneConfig = superUserNode.getRemoteAssigneConfig();

        String result = HttpUtil.flowExtensionHttpRequest(
                new HttpUtil.ExtensionHttpRequestParams(remoteAssigneConfig, paramMap, flowId, processInstanceId, null, null, null, tenantId, node.getId(), MapUtil.getInt(paramMap,
                        FlyFlowConstant.VariableKey.NODE_TYPE), null, null));


        List<NodeUser> nodeUserList = JsonUtil.parseArray(result, NodeUser.class);
        for (NodeUser nodeUser : nodeUserList) {
            nodeUser.setType(NodeUserTypeEnum.USER.getValue());
            nodeUser.setTenantId(processTenantId);
        }


        return nodeUserList;


    }
}

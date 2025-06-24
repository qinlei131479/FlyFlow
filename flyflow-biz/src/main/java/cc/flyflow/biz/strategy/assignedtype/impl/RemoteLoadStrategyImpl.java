package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 远程加载人员信息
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
        return TenantUtil.setAndReverse(processTenantId,()-> {

            SuperUserNode superUserNode= (SuperUserNode) node;

            HttpSetting remoteAssigneConfig = superUserNode.getRemoteAssigneConfig();

            String result = HttpUtil.flowExtensionHttpRequest(remoteAssigneConfig, paramMap,
                    flowId,
                    processInstanceId,
                    null, null,
                    null,
                    tenantId, node.getId(), MapUtil.getInt(paramMap,
                            FlyFlowConstant.VariableKey.NODE_TYPE), null, null);


            //岗位
            List<NodeUser> nodeUserList = JsonUtil.parseArray(result,NodeUser.class);
            for (NodeUser nodeUser : nodeUserList) {
                nodeUser.setType(NodeUserTypeEnum.USER.getValue());
                nodeUser.setTenantId(processTenantId);
            }




            return nodeUserList;

        });

    }
}

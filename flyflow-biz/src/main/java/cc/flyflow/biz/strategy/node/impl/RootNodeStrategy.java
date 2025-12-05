package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.vo.node.NodeFormatUserCombineVo;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author xiaoge
 */
@Component
@Slf4j
public class RootNodeStrategy implements NodeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.ROOT.getValue());
    }

    @Override
    public void handleNodeShow(Map<String, Object> paramMap, String mainNodeId,
                               String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList, String flowId,
                               String tenantId, String processTenantId, String currentTaskId, String currentMainNodeIdOfTask, String currentNodeUniqueIdOfTask,
                               String currentNodeIdOfTask, String currentMainNodeUniqueIdOfTask) {
        //发起节点
        if (CharSequenceUtil.isBlank(processInstanceId)) {
            NodeFormatUserVo nodeFormatUserVo = buildUser(UserUtil.getCurrentUserId(), processTenantId);

            ArrayList<NodeFormatUserVo> nodeFormatUserVos = CollUtil.newArrayList(nodeFormatUserVo);
            nodeVo.setNodeFormatUserCombineVo(new NodeFormatUserCombineVo(nodeFormatUserVos,new ArrayList<>()));
        } else {


            NodeFormatUserCombineVo nodeFormatUserCombineVo = buildApproveDesc(processInstanceId, node.getMainNodeUniqueId(), node.getId(),
                    StrUtil.format(NodeTypeEnum.ROOT.getCoreNodeIdFormat(),node.getId())
            );

            nodeVo.setNodeFormatUserCombineVo(nodeFormatUserCombineVo);



        }
    }
}

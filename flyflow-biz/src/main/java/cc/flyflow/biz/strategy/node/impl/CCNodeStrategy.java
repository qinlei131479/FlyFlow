package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.constants.NodeFormatUserVoStatusEnum;
import cc.flyflow.biz.entity.ProcessInstanceCopy;
import cc.flyflow.biz.service.IProcessInstanceCopyService;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategyFactory;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.vo.node.NodeFormatUserCombineVo;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class CCNodeStrategy implements NodeStrategy, InitializingBean {

    @Resource
    private IProcessInstanceCopyService processInstanceCopyService;

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.CC.getValue());
    }

    @Override
    public void handleNodeShow(Map<String, Object> paramMap, String mainNodeId,
                               String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList, String flowId, String tenantId, String processTenantId, String currentTaskId, String currentMainNodeIdOfTask, String currentNodeUniqueIdOfTask, String currentNodeIdOfTask, String currentMainNodeUniqueIdOfTask) {
        SuperUserNode superUserNode = (SuperUserNode) node;
        Integer assignedType = superUserNode.getAssignedType();

        List<NodeFormatUserVo> nodeFormatUserVoList = new ArrayList<>();

        if (CharSequenceUtil.isAllNotBlank(processInstanceId, node.getMainNodeUniqueId())) {
            List<NodeFormatUserVo> nodeFormatUserVos = handleDbData(processInstanceId, node.getMainNodeUniqueId(),
                    mainNodeId, processTenantId);

            nodeFormatUserVoList.addAll(nodeFormatUserVos);

            for (NodeFormatUserVo nodeFormatUserVo : nodeFormatUserVoList) {
                nodeFormatUserVo.setStatus(NodeFormatUserVoStatusEnum.YJS.getValue());
            }
        } else {
            ApprovalNodeAssignedTypeStrategy strategy = ApprovalNodeAssignedTypeStrategyFactory.getStrategy(assignedType);
            if (strategy != null) {
                List<NodeUser> nodeUserList = strategy.handle(superUserNode, processInstanceId, paramMap, flowId, tenantId, processTenantId, mainNodeId);
                List<NodeFormatUserVo> nodeFormatUserVos = buildBatchUser(nodeUserList, false, processTenantId, true);
                nodeFormatUserVoList.addAll(nodeFormatUserVos);
            }
        }
        nodeVo.setNodeFormatUserCombineVo(new NodeFormatUserCombineVo(nodeFormatUserVoList,new ArrayList<>()));
    }

    private List<NodeFormatUserVo> handleDbData(String processInstanceId, String nodeUniqueId,
                                                String nodeId, String processTenantId) {
        List<ProcessInstanceCopy> list = processInstanceCopyService

                .list(QueryWrapper.create().eq(ProcessInstanceCopy::getProcessInstanceId, processInstanceId)
                        .eq(ProcessInstanceCopy::getNodeUniqueId, nodeUniqueId)
                        .eq(ProcessInstanceCopy::getNodeId, nodeId)
                        .eq(ProcessInstanceCopy::getTenantId, processTenantId)
                        .orderBy(ProcessInstanceCopy::getCreateTime, true));

        if (CollUtil.isNotEmpty(list)) {

            List<NodeUser> nodeUserList = new ArrayList<>();
            for (ProcessInstanceCopy processInstanceCopy : list) {
                NodeUser nodeUser =
                        NodeUser.builder().id(processInstanceCopy.getUserId()).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                nodeUserList.add(nodeUser);
            }
            return buildBatchUser(nodeUserList, true, processTenantId, true);
        }
        return new ArrayList<>();
    }
}

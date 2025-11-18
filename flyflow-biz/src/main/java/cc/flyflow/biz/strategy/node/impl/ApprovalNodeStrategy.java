package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.biz.vo.node.NodeFormatUserCombineVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Opt;
import cn.hutool.core.util.StrUtil;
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
public class ApprovalNodeStrategy implements NodeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.APPROVAL.getValue());
    }

    @Override
    public void handleNodeShow(Map<String, Object> paramMap,
                               String mainNodeId,
                               String processInstanceId,
                               Node approveNode,
                               NodeShowVo nodeVo,
                               List<String> selectUserNodeIdList,
                               String flowId,
                               String tenantId,
                               String processTenantId,
                               String currentTaskId,
                               String currentMainNodeIdOfTask,
                               String currentNodeUniqueIdOfTask,
                               String currentNodeIdOfTask, String currentMainNodeUniqueIdOfTask) {

        SuperUserNode superUserNode= (SuperUserNode) approveNode;

        handleUserNode(superUserNode, nodeVo, selectUserNodeIdList, paramMap, processInstanceId,
                NodeTypeEnum.APPROVAL.getValue(), flowId, tenantId, processTenantId, mainNodeId, mainNodeId, approveNode.getMainNodeUniqueId(), currentNodeUniqueIdOfTask);

        NodeFormatUserCombineVo nodeFormatUserCombineVo = nodeVo.getNodeFormatUserCombineVo();

        //获取nodeUniqueId
        List<ProcessInstanceNodeRecord> processInstanceNodeRecordList = CollUtil.newArrayList(ThreadLocalBizUtil.getProcessInstanceNodeRecordList());
        //获取具体的当前节点

        ProcessInstanceNodeRecord processInstanceNodeRecord = processInstanceNodeRecordList.stream()
                .filter(w -> StrUtil.equals(w.getNodeId(), nodeVo.getId()))
                .filter(w -> StrUtil.equals(w.getMainNodeUniqueId(), nodeVo.getMainNodeUniqueId()))
                .findFirst().orElse(null);
        buildApproveNodeExtraShow(processInstanceId, processTenantId, currentTaskId, currentMainNodeUniqueIdOfTask,
                nodeFormatUserCombineVo, superUserNode,approveNode.getMainNodeUniqueId(),
                Opt.ofNullable(processInstanceNodeRecord).map(ProcessInstanceNodeRecord::getStatus).orElse(null)
                , nodeVo.getId(), currentNodeIdOfTask);
    }


}

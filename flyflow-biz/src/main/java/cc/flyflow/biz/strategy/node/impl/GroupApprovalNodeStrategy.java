package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.utils.BizNodeUtil;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.biz.vo.node.NodeFormatUserCombineVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.dto.node.GroupApproveNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Opt;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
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
public class GroupApprovalNodeStrategy implements NodeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.GROUP_APPROVAL.getValue());
    }

    /**
     * 处理节点基础信息
     *
     * @param nodeShowVo        显示的节点对象
     * @param node              业务节点
     * @param processInstanceId 流程实例id
     */
    @Override
    public void handleNodeBaseInfo(NodeShowVo nodeShowVo, Node node, String processInstanceId) {
        //节点唯一id
        String mainNodeUniqueId = node.getMainNodeUniqueId();
        ProcessInstanceNodeRecord processNodeRecord = null;
        if (CharSequenceUtil.isAllNotBlank(mainNodeUniqueId, processInstanceId)) {
            //节点执行了

            List<ProcessInstanceNodeRecord> processInstanceNodeRecordList = ThreadLocalBizUtil.getProcessInstanceNodeRecordList();

            List<ProcessInstanceNodeRecord> processNodeRecordList = processInstanceNodeRecordList.stream()
                    .filter(w -> CharSequenceUtil.equals(w.getMainNodeUniqueId(), mainNodeUniqueId))
                    .filter(w -> BizNodeUtil.getFinalNodeIdList(node.getId()).contains(w.getMainNodeId()))
                    .toList();

            ProcessInstanceNodeRecord processInstanceNodeRecordOfEnd = processNodeRecordList.stream()
                    .filter(w -> ObjectUtil.equals(w.getStartEndMainNodeType(), FlyFlowConstant.ProcessMainNodeStartEndType.END))
                    .findFirst().orElse(null);

            processNodeRecord = processNodeRecordList.get(0);

            //默认进行中
            nodeShowVo.setStatus(ProcessInstanceNodeRecordStatusEnum.JXZ.getValue());
            if (processInstanceNodeRecordOfEnd != null) {
                nodeShowVo.setStatus(ProcessInstanceNodeRecordStatusEnum.YJS.getValue());
                processNodeRecord = processInstanceNodeRecordOfEnd;

            }else{
                //判断是否有撤销的
                ProcessInstanceNodeRecord processInstanceNodeRecordYcx = processNodeRecordList.stream()
                        .filter(w -> ObjectUtil.equals(w.getStatus(), ProcessInstanceNodeRecordStatusEnum.YCX.getValue()))
                        .findFirst().orElse(null);
                if (processInstanceNodeRecordYcx != null) {
                    nodeShowVo.setStatus(ProcessInstanceNodeRecordStatusEnum.YCX.getValue());
                }
            }

//            nodeShowVo.setNodeUniqueId(processNodeRecord.getNodeUniqueId());


            nodeShowVo.setMainNodeUniqueId(mainNodeUniqueId);
            nodeShowVo.setProcessInstanceId(processInstanceId);

        }

        if (CharSequenceUtil.isAllNotBlank(processInstanceId, node.getMainNodeUniqueId()) && processNodeRecord != null) {

            //处理时间显示

            nodeShowVo.setShowTimeStr(cc.flyflow.outer.api.utils.DateUtil.dateShow(processNodeRecord.getStartTime()));
            if (processNodeRecord.getEndTime() != null) {
                nodeShowVo.setShowTimeStr(cc.flyflow.outer.api.utils.DateUtil.dateShow(processNodeRecord.getEndTime()));
            }


        }
    }

    @Override
    public void handleNodeShow(Map<String, Object> paramMap,
                               String mainNodeId,
                               String processInstanceId,
                               Node node,
                               NodeShowVo nodeVo,
                               List<String> selectUserNodeIdList,
                               String flowId,
                               String tenantId,
                               String processTenantId,
                               String currentTaskId,
                               String currentMainNodeIdOfTask, String currentNodeUniqueIdOfTask, String currentNodeIdOfTask, String currentMainNodeUniqueIdOfTask) {

        GroupApproveNode groupApproveNode = (GroupApproveNode) node;

        List<NodeFormatUserCombineVo> multiUserVoList = new ArrayList<>();


        for (SuperUserNode superUserNode : groupApproveNode.getGroupUserList()) {

            //此处是通过策略处理 审批人 抄送人和 合同签署人相关的用户数据的
            handleUserNode(superUserNode, nodeVo, selectUserNodeIdList, paramMap, processInstanceId,
                    NodeTypeEnum.GROUP_APPROVAL.getValue(), flowId, tenantId, processTenantId, mainNodeId, superUserNode.getId(), node.getMainNodeUniqueId(), currentNodeUniqueIdOfTask);

            NodeFormatUserCombineVo nodeFormatUserCombineVo = nodeVo.getNodeFormatUserCombineVo();



            //获取具体的当前节点
            List<ProcessInstanceNodeRecord> processInstanceNodeRecordList = CollUtil.newArrayList(ThreadLocalBizUtil.getProcessInstanceNodeRecordList());

            ProcessInstanceNodeRecord processInstanceNodeRecord = processInstanceNodeRecordList.stream()
                    .filter(w -> StrUtil.equals(w.getNodeId(), superUserNode.getId()))
                    .filter(w -> StrUtil.equals(w.getMainNodeUniqueId(), nodeVo.getMainNodeUniqueId()))
                    .findFirst().orElse(null);
            buildApproveNodeExtraShow(processInstanceId, processTenantId, currentTaskId, currentMainNodeUniqueIdOfTask,
                    nodeFormatUserCombineVo, superUserNode,nodeVo.getMainNodeUniqueId(),
                    Opt.ofNullable(processInstanceNodeRecord).map(ProcessInstanceNodeRecord::getStatus).orElse(null)
                    , superUserNode.getId(), currentNodeIdOfTask);



            multiUserVoList.add(nodeFormatUserCombineVo);



        }
        nodeVo.setNodeFormatUserCombineVo(null);

        nodeVo.setNodeFormatUserCombineVoList(multiUserVoList);




    }
}

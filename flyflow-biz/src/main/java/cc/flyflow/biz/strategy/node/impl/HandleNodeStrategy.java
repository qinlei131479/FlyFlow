package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.vo.node.NodeFormatUserCombineVo;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.inner.api.dto.node.HandleNode;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author xiaoge
 */
@Component
@Slf4j
public class HandleNodeStrategy implements NodeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.HANDLE.getValue());
    }

    @Override
    public void handleNodeShow(Map<String, Object> paramMap, String mainNodeId,
                               String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList, String flowId, String tenantId, String processTenantId, String currentTaskId, String currentMainNodeIdOfTask, String currentNodeUniqueIdOfTask, String currentNodeIdOfTask, String currentMainNodeUniqueIdOfTask) {
        handleUserNode((SuperUserNode) node, nodeVo, selectUserNodeIdList, paramMap, processInstanceId,
                NodeTypeEnum.HANDLE.getValue(), flowId, tenantId, processTenantId, mainNodeId, mainNodeId, node.getMainNodeUniqueId(), currentMainNodeIdOfTask);

        HandleNode approveNode = (HandleNode) node;


        NodeFormatUserCombineVo nodeFormatUserCombineVo = nodeVo.getNodeFormatUserCombineVo();
        List<NodeFormatUserVo> nodeFormatUserVoList = nodeFormatUserCombineVo.getMultiUserVoList();

        //处理是会签 获取 还是顺签
        if (CollUtil.isNotEmpty(nodeFormatUserVoList)) {
            Integer multipleMode = approveNode.getMultipleMode();
            nodeFormatUserCombineVo.setApproveMultipleMode(multipleMode);

            if (
                    multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ONE
            ) {
                //或签
                nodeFormatUserCombineVo.setApproveMultipleModeShow("或签");
            }
            if (
                    multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME
            ) {
                //会签
                nodeFormatUserCombineVo.setApproveMultipleModeShow("会签[全部通过]");


                BigDecimal completeRate = approveNode.getCompleteRate();
                nodeFormatUserCombineVo.setApproveMultipleModeCompleteRate(completeRate);
                if (completeRate != null && completeRate.compareTo(BigDecimal.valueOf(100)) != 0) {
                    nodeFormatUserCombineVo.setApproveMultipleModeShow(CharSequenceUtil.format("会签({}%比例通过)", completeRate));
                }
            }
            if (
                    multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT
            ) {
                //顺签
                nodeFormatUserCombineVo.setApproveMultipleModeShow("依次审批");

                //判断如果是正在处理中 渲染未执行的用户数据


                if (nodeVo.getStatus() == ProcessInstanceNodeRecordStatusEnum.JXZ.getValue().intValue()) {

                    List<NodeFormatUserVo> formatUserVoList = buildNoExecutionNodeInfo((SuperUserNode) node, paramMap, processInstanceId, flowId, tenantId, processTenantId, mainNodeId);



                    //最大的问题是如何定位到未执行的人员  因为涉及到转办 委派等 甚至一段时间之后 重新计算的人员和当时创建节点的人员不一样
                    List<NodeFormatUserVo> tempList = new ArrayList<>();

                    for (NodeFormatUserVo nodeFormatUserVo : formatUserVoList) {
                        //用户存在了 就不处理了
                        boolean b = nodeFormatUserVoList.stream().anyMatch(w -> CharSequenceUtil.equals(w.getId(), nodeFormatUserVo.getId()));
                        if (b) {
                            continue;
                        }
                        tempList.add(nodeFormatUserVo);


                    }


                    nodeFormatUserCombineVo.getMultiUserVoList().addAll(tempList);

                }

            }
        }
    }
}

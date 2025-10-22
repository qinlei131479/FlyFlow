package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.inner.api.dto.node.HandleNode;
import cc.flyflow.inner.api.dto.node.Node;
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
 * @author zhj
 */
@Component
@Slf4j
public class HandleNodeStrategy implements NodeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.HANDLE.getValue());
    }

    @Override
    public void handleNodeShow(Map<String, Object> paramMap, String nodeId, List<NodeFormatUserVo> nodeFormatUserVoList,
                               String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList, String flowId, String tenantId, String processTenantId, String currentTaskId, String currentNodeIdOfTask, String currentNodeUniqueIdOfTask) {
        handleUserNode(node, nodeVo, selectUserNodeIdList, paramMap, processInstanceId,
                NodeTypeEnum.HANDLE.getValue(), nodeFormatUserVoList, flowId, tenantId, processTenantId);

        HandleNode approveNode = (HandleNode) node;

        //处理是会签 获取 还是顺签
        if (CollUtil.isNotEmpty(nodeFormatUserVoList)) {
            Integer multipleMode = approveNode.getMultipleMode();
            nodeVo.setApproveMultipleMode(multipleMode);

            if (
                    multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ONE
            ) {
                //或签
                nodeVo.setApproveMultipleModeShow("或签");
            }
            if (
                    multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME
            ) {
                //会签
                nodeVo.setApproveMultipleModeShow("会签[全部通过]");


                BigDecimal completeRate = approveNode.getCompleteRate();
                nodeVo.setApproveMultipleModeCompleteRate(completeRate);
                if (completeRate != null && completeRate.compareTo(BigDecimal.valueOf(100)) != 0) {
                    nodeVo.setApproveMultipleModeShow(CharSequenceUtil.format("会签({}%比例通过)", completeRate));
                }
            }
            if (
                    multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT
            ) {
                //顺签
                nodeVo.setApproveMultipleModeShow("依次审批");

                //判断如果是正在处理中 渲染未执行的用户数据


                if (nodeVo.getStatus() == ProcessInstanceNodeRecordStatusEnum.JXZ.getValue().intValue()) {

                    List<NodeFormatUserVo> list = new ArrayList<>();
                    buildNoExecutionNodeInfo(node, paramMap, processInstanceId, list, flowId, tenantId, processTenantId);


                    //最大的问题是如何定位到未执行的人员  因为涉及到转办 委派等 甚至一段时间之后 重新计算的人员和当时创建节点的人员不一样
                    List<NodeFormatUserVo> tempList = new ArrayList<>();

                    for (NodeFormatUserVo nodeFormatUserVo : list) {
                        //用户存在了 就不处理了
                        boolean b = nodeFormatUserVoList.stream().anyMatch(w -> CharSequenceUtil.equals(w.getId(), nodeFormatUserVo.getId()));
                        if (b) {
                            continue;
                        }
                        tempList.add(nodeFormatUserVo);


                    }
                    nodeFormatUserVoList.addAll(tempList);


                }

            }
        }
    }
}

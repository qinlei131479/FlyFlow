package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.biz.vo.node.NodeFormatUserCombineVo;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cn.hutool.core.collection.CollUtil;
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
public class RootNodeStrategy implements NodeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.ROOT.getValue());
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
                    .filter(w ->node.getId().equals(w.getMainNodeId()))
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

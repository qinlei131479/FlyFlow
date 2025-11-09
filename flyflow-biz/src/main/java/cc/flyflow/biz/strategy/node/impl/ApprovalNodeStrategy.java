package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.TaskResultDto;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zhj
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
                               String currentNodeIdOfTask) {

        SuperUserNode superUserNode= (SuperUserNode) approveNode;

        handleUserNode(superUserNode, nodeVo, selectUserNodeIdList, paramMap, processInstanceId,
                NodeTypeEnum.APPROVAL.getValue(), flowId, tenantId, processTenantId, mainNodeId, mainNodeId, approveNode.getMainNodeUniqueId(), currentNodeUniqueIdOfTask);


        //判断任务过期的时间  同一个节点 才去查询 提高效率
        if (CharSequenceUtil.isNotBlank(currentTaskId) && CharSequenceUtil.equals(currentNodeUniqueIdOfTask, nodeVo.getNodeUniqueId())) {
            TaskResultDto taskResultDto = CoreHttpUtil.queryTask(currentTaskId, null, processTenantId).getData();
            Date dueDate = taskResultDto.getDueDate();
            if (dueDate != null) {
                nodeVo.setTaskDueDate(DateUtil.format(dueDate, "yyyy-MM-dd HH:mm"));
            }
        }
        List<NodeFormatUserVo> nodeFormatUserVoList = nodeVo.getNodeFormatUserCombineVo().getMultiUserVoList();
        //处理是会签 获取 还是顺签
        if (CollUtil.isNotEmpty(nodeFormatUserVoList)) {
            Integer multipleMode = superUserNode.getMultipleMode();
            nodeVo.setApproveMultipleMode(multipleMode);

            if (multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ONE) {
                //或签
                nodeVo.setApproveMultipleModeShow("或签");
                Boolean completeType = superUserNode.getCompleteType();

                Integer completeNum = superUserNode.getCompleteNum();

                BigDecimal completeRate = superUserNode.getCompleteRate();
                nodeVo.setApproveMultipleModeCompleteRate(completeRate);
                if (completeType.booleanValue()) {
                    //按比例
                    if (completeRate != null && completeRate.compareTo(BigDecimal.valueOf(100)) != 0) {
                        nodeVo.setApproveMultipleModeShow(CharSequenceUtil.format("或签比例：{}%", completeRate));

                    }
                } else {
                    //按数量
                    if (completeNum != null) {
                        nodeVo.setApproveMultipleModeShow(CharSequenceUtil.format("或签数量：{}", completeNum));

                    }
                }

            } else if (multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME) {
                //会签
                nodeVo.setApproveMultipleModeShow("会签[全部通过]");

                Boolean completeType = superUserNode.getCompleteType();

                Integer completeNum = superUserNode.getCompleteNum();

                BigDecimal completeRate = superUserNode.getCompleteRate();
                nodeVo.setApproveMultipleModeCompleteRate(completeRate);
                if (completeType.booleanValue()) {
                    //按比例
                    if (completeRate != null && completeRate.compareTo(BigDecimal.valueOf(100)) != 0) {
                        nodeVo.setApproveMultipleModeShow(CharSequenceUtil.format("会签比例：{}%", completeRate));

                    }
                } else {
                    //按数量
                    if (completeNum != null) {
                        nodeVo.setApproveMultipleModeShow(CharSequenceUtil.format("会签数量：{}", completeNum));

                    }
                }
            } else if (multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_PART_SAME) {
                //并签
                nodeVo.setApproveMultipleModeShow("并签[全部通过]");

                Boolean completeType = superUserNode.getCompleteType();

                Integer completeNum = superUserNode.getCompleteNum();

                BigDecimal completeRate = superUserNode.getCompleteRate();
                nodeVo.setApproveMultipleModeCompleteRate(completeRate);
                if (completeType.booleanValue()) {
                    //按比例
                    if (completeRate != null && completeRate.compareTo(BigDecimal.valueOf(100)) != 0) {
                        nodeVo.setApproveMultipleModeShow(CharSequenceUtil.format("并签比例：{}%", completeRate));
                    }
                } else {
                    //按数量
                    if (completeNum != null) {
                        nodeVo.setApproveMultipleModeShow(CharSequenceUtil.format("并签数量：{}", completeNum));
                    }
                }

            } else if (multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT) {
                //顺签
                nodeVo.setApproveMultipleModeShow("依次审批");

                //判断如果是正在处理中 渲染未执行的用户数据


                if (nodeVo.getStatus() == ProcessInstanceNodeRecordStatusEnum.JXZ.getValue().intValue()) {


                    //查询变量
                    Map<String, Object> params =
                            CoreHttpUtil.queryExecutionVariablesOfProcessing(processInstanceId,approveNode.getMainNodeUniqueId()).getData();

                    //所有的执行人
                    List<String> userList = (List<String>) params.get(FlyFlowConstant.VariableKey.ASSIGNEE_LIST);


                    //实例总数
                    int nrOfInstances = (int) params.get(FlyFlowConstant.FlowableVariable.NR_OF_INSTANCES);
                    //完成的实例数
                    int nrOfCompletedInstances = (int) params.get(FlyFlowConstant.FlowableVariable.NR_OF_COMPLETED_INSTANCES);

                    List<NodeFormatUserVo> tempList = new ArrayList<>();

                    //此处根据执行的数量 计算出未执行的 截取 添加到后面
                    List<String> sub = CollUtil.sub(userList, nrOfCompletedInstances + 1, nrOfInstances);

                    if (CollUtil.isNotEmpty(sub)) {

                        List<NodeUser> nodeUserList = new ArrayList<>();
                        for (String s : sub) {
                            NodeUser nodeUser = NodeUser.builder().id(s).type(NodeUserTypeEnum.USER.getValue()).build();
                            nodeUserList.add(nodeUser);
                        }

                        List<NodeFormatUserVo> nodeFormatUserVos = buildBatchUser(nodeUserList, true, processTenantId, true);
                        tempList.addAll(nodeFormatUserVos);
                    }


                    nodeFormatUserVoList.addAll(tempList);


                }

            }
        }
    }
}

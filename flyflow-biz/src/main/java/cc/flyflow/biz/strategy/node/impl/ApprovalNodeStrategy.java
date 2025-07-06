package cc.flyflow.biz.strategy.node.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.strategy.node.NodeStrategy;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.TaskResultDto;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.ApproveNode;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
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
    public void handleNodeShow(Map<String, Object> paramMap, String nodeId, List<NodeFormatUserVo> nodeFormatUserVoList,
                               String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList,
                               String flowId, String tenantId, String processTenantId, String currentTaskId) {
        handleUserNode(node, nodeVo, selectUserNodeIdList, paramMap, processInstanceId,
                NodeTypeEnum.APPROVAL.getValue(), nodeFormatUserVoList, flowId, tenantId, processTenantId);

        ApproveNode approveNode = (ApproveNode) node;

        //判断任务过期的时间
        if(StrUtil.isNotBlank(currentTaskId)){
            TaskResultDto taskResultDto = CoreHttpUtil.queryTask(currentTaskId, null, processTenantId).getData();
            Date dueDate = taskResultDto.getDueDate();
            String nodeId1 = taskResultDto.getNodeId();
            if (dueDate != null&&StrUtil.equals(nodeId1,nodeId)) {
                nodeVo.setTaskDueDate(DateUtil.format(dueDate,"yyyy-MM-dd HH:mm"));
            }
        }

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
                    nodeVo.setApproveMultipleModeShow(StrUtil.format("会签({}%比例通过)", completeRate));
                }
            }
            if (
                    multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT
            ) {
                //顺签
                nodeVo.setApproveMultipleModeShow("依次审批");

                //判断如果是正在处理中 渲染未执行的用户数据

                //查询所有的taskid
//                Set<String> taskIdSet =
//                        nodeFormatUserVoList.stream().map(NodeFormatUserVo::getTaskId).filter(StrUtil::isNotBlank).collect(Collectors.toSet());

                if (nodeVo.getStatus() == ProcessInstanceNodeRecordStatusEnum.JXZ.getValue().intValue()) {



                    //查询变量
                    Map<String, Object> params =
                            CoreHttpUtil.queryExecutionVariablesOfProcessing(node.getExecutionId()).getData();

                    //所有的执行人
                    List<String> userList = (List<String>) params.get(FlyFlowConstant.VariableKey.ASSIGNEE_LIST);


                    //实例总数
                    int nrOfInstances = (int) params.get(FlyFlowConstant.FlowableVariable.NR_OF_INSTANCES);
                    //完成的实例数
                    int nrOfCompletedInstances = (int) params.get(FlyFlowConstant.FlowableVariable.NR_OF_COMPLETED_INSTANCES);

                    List<NodeFormatUserVo> tempList=new ArrayList<>();

                    //此处根据执行的数量 计算出未执行的 截取 添加到后面
                    List<String> sub = CollUtil.sub(userList, nrOfCompletedInstances + 1, nrOfInstances);

                    if(CollUtil.isNotEmpty(sub)){

                        List<NodeUser> nodeUserList=new ArrayList<>();
                        for (String s : sub) {
                            NodeUser nodeUser = NodeUser.builder().id(s).type(NodeUserTypeEnum.USER.getValue()).build();
                             nodeUserList.add(nodeUser);
                        }

                        List<NodeFormatUserVo> nodeFormatUserVos = buildBatchUser(nodeUserList, true, processTenantId);
                        tempList.addAll(nodeFormatUserVos);
                    }



                    nodeFormatUserVoList.addAll(tempList);



                }

            }
        }
    }
}

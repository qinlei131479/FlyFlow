package cc.flyflow.core.strategy.usernode.impl;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.dto.FlowSettingDto;
import cc.flyflow.common.dto.ProcessInstanceAssignUserRecordParamDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TaskDto;
import cc.flyflow.common.dto.flow.Nobody;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.SameAsStarter;
import cc.flyflow.common.dto.flow.node.ApproveNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.NodeUtil;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.strategy.usernode.NodeStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.log.StaticLog;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.START_NODE;
import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY;

@Component("coreApproveNodeStrategy")
@Slf4j
public class ApproveNodeStrategy implements NodeStrategy, InitializingBean {

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.APPROVAL.getValue());
    }

    /**
     * 返回执行人id列表
     *
     * @param execution
     * @return
     */
    @Override
    public List<String> resolveAssignee(DelegateExecution execution) {
        return resolveCommonAssignee(execution);
    }

    /**
     * 处理审批人和发起人一致的情况
     *
     * @param userIdList         已经计算出来的用户id列表
     * @param node         节点
     * @param flowId
     * @param flowUniqueId
     * @param execution
     * @return
     */
    @Override
    public void handleSameAsStarter(Node node, List<String> userIdList, String rootUserId, String flowId,
                                 String flowUniqueId, DelegateExecution execution) {

        String nodeId = node.getId();
        String processInstanceId = execution.getProcessInstanceId();
        String tenantId = execution.getTenantId();
        String executionId = execution.getId();

        ApproveNode approveNode = (ApproveNode) node;


        SameAsStarter sameAsStarter = approveNode.getSameAsStarter();
        if (sameAsStarter != null && userIdList.contains(rootUserId)) {
            String handler = sameAsStarter.getHandler();
            if (StrUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_PASS, handler)) {
                userIdList.remove(rootUserId);

                //删除了发起人 ---保存一条已失效的记录
                saveRemovedUserToBiz(rootUserId, flowId, processInstanceId, nodeId, executionId, approveNode, flowUniqueId, tenantId);


            } else if (StrUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_ADMIN, handler)) {
                R<String> longR = BizHttpUtil.queryProcessAdmin(flowId, tenantId);
                String adminId = longR.getData();
                int index = userIdList.indexOf(rootUserId);
                userIdList.remove(rootUserId);
                if (StrUtil.isNotBlank(adminId) && !userIdList.contains(adminId)) {
                    userIdList.add(index, adminId);

                }
            } else if (StrUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_DEPT_LEADER, handler)) {
                int index = userIdList.indexOf(rootUserId);
                userIdList.remove(rootUserId);


                {
                    //去获取主管

                    Object deptId = execution.getVariable(START_USER_MAIN_DEPTID_KEY);


                    R<List<DeptDto>> r =
                            BizHttpUtil.queryParentDeptList(Convert.toStr(deptId), tenantId);

                    List<DeptDto> deptDtoList = r.getData();
                    if (CollUtil.isNotEmpty(deptDtoList)) {
                        if (!deptDtoList.isEmpty()) {
                            DeptDto deptDto = deptDtoList.get(0);
                            List<String> leaderUserIdList = deptDto.getLeaderUserIdList();
                            if (CollUtil.isNotEmpty(leaderUserIdList)) {
                                for (String s : leaderUserIdList) {
                                    if (!userIdList.contains(s)) {
                                        userIdList.add(index, s);
                                    }
                                }
                            }
                        }
                    }

                }
            } else if (StrUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_PARENT, handler)) {
                //直属领导处理
                int index = userIdList.indexOf(rootUserId);
                userIdList.remove(rootUserId);
                //去获取直属领导
                Map<String, Object> map = BizHttpUtil.queryUserInfo(rootUserId, tenantId).getData();
                UserDto userDto = BeanUtil.toBean(map, UserDto.class, CopyOptions.create());
                String parentId = userDto.getParentId();
                if (StrUtil.isNotBlank(parentId) && !userIdList.contains(parentId)) {
                    userIdList.add(index, parentId);

                }


            }
        }
    }

    /**
     * 处理流程中人员去重的数据
     *
     * @param node
     * @param userIdList
     * @param rootUserId
     * @param flowId
     * @param flowUniqueId
     * @param execution
     */
    @Override
    public void handleSameAtFlow(Node node, List<String> userIdList, String rootUserId, String flowId, String flowUniqueId, DelegateExecution execution) {
        String nodeId = node.getId();
        String processInstanceId = execution.getProcessInstanceId();
        String tenantId = execution.getTenantId();
        String executionId = execution.getId();


        //如果是驳回的情况 不处理去重
        FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(flowId, tenantId).getData();
        FlowSettingDto.Distinct distinct = flowSettingDto.getDistinct();
        if (distinct != null && distinct.getEnable()) {

            List<String> existUserIdList = new ArrayList<>();
            for (String userId : userIdList) {
                //找出当前流程里 所有处理过的任务
                List<TaskDto> taskDtos = FlowableUtils.queryApproveDataAtUnFinishedProcess(processInstanceId,
                        userId, tenantId);


                if (!taskDtos.isEmpty()) {
                    //存在已经审批过的了
                    if (distinct.getValue().intValue() == FlyFlowConstant.ProcessSettingDistinctValueClass.ALL) {
                        existUserIdList.add(userId);
                    }
                    if (distinct.getValue().intValue() == FlyFlowConstant.ProcessSettingDistinctValueClass.CONTINUED) {
                        //判断上一个节点是否是审批节点 并且 也是同一个人

                        Node rootNode = ParamDataStoreFactory.getInstance().getNode(flowId,
                                START_NODE, tenantId);

                        List<Node> parentNodeUntilRoot = NodeUtil.getParentNodeUntilRoot(rootNode, nodeId);
                        StaticLog.info("上级所有的节点：{}", parentNodeUntilRoot.stream().map(w -> w.getId()).collect(Collectors.toList()));

                        if (CollUtil.isNotEmpty(parentNodeUntilRoot)) {
                            //找到上面的第一个节点
                            Node node1 = parentNodeUntilRoot.get(0);
                            if (node1.getType().intValue() == NodeTypeEnum.APPROVAL.getValue()) {
                                //如果是审批节点
                                //同一个执行人 同一个唯一id
                                long count = taskDtos.stream().filter(w -> w.getNodeId().equals(node1.getId()))
                                        .filter(w -> w.getAssign().equals(userId))
                                        .filter(w -> StrUtil.equals(w.getFlowUniqueId(), flowUniqueId))
                                        .count();
                                if (count > 0) {
                                    existUserIdList.add(userId);
                                }
                            }
                        }

                    }
                }

            }
            //不处理了 但是要添加到已失效的任务里
            if (CollUtil.isNotEmpty(existUserIdList)) {
                for (String s : existUserIdList) {
                    //删除了发起人 ---保存一条已失效的记录
                    saveRemovedUserToBiz(s, flowId, processInstanceId, nodeId, executionId, node, flowUniqueId, tenantId);
                }
            }
            userIdList.removeAll(existUserIdList);
        }
    }

    /**
     * 查询处理人为空的配置
     *
     * @param node 节点
     * @return
     */
    @Override
    public Nobody getNobody(Node node) {
        ApproveNode approveNode = (ApproveNode) node;
        return approveNode.getNobody();
    }


    /**
     * 保存被移除的用户到业务系统重--为了展示用
     *
     * @param userId
     * @param flowId
     * @param processInstanceId
     * @param nodeId
     * @param executionId
     * @param node
     * @param flowUniqueId
     * @param tenantId
     */
    private static void saveRemovedUserToBiz(String userId, String flowId, String processInstanceId, String nodeId, String executionId,
                                             Node node, String flowUniqueId, String tenantId) {
        ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto = new ProcessInstanceAssignUserRecordParamDto();
        processInstanceAssignUserRecordParamDto.setFlowId(flowId);
        processInstanceAssignUserRecordParamDto.setProcessInstanceId(processInstanceId);
//                        processInstanceAssignUserRecordParamDto.setData();
//                        processInstanceAssignUserRecordParamDto.setLocalData();
        processInstanceAssignUserRecordParamDto.setNodeId(nodeId);
        processInstanceAssignUserRecordParamDto.setUserId(userId);
        processInstanceAssignUserRecordParamDto.setExecutionId(null);
        processInstanceAssignUserRecordParamDto.setParentExecutionId(executionId);
        processInstanceAssignUserRecordParamDto.setTaskId(null);
        processInstanceAssignUserRecordParamDto.setNodeName(node.getNodeName());
        processInstanceAssignUserRecordParamDto.setFlowUniqueId(flowUniqueId);
//                        processInstanceAssignUserRecordParamDto.setTaskType();
        processInstanceAssignUserRecordParamDto.setTenantId(tenantId);
        processInstanceAssignUserRecordParamDto.setAuto(true);

        BizHttpUtil.addCanceledTask(processInstanceAssignUserRecordParamDto, tenantId);
    }
}

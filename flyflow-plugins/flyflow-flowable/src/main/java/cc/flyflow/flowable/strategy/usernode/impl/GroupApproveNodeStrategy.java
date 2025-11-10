package cc.flyflow.flowable.strategy.usernode.impl;

import cc.flyflow.flowable.node.AssignUserStrategyFactory;
import cc.flyflow.flowable.param.ParamDataStoreFactory;
import cc.flyflow.flowable.strategy.usernode.NodeStrategy;
import cc.flyflow.flowable.utils.BizHttpUtil;
import cc.flyflow.flowable.utils.FlowableUtils;
import cc.flyflow.flowable.vo.response.QueryUserApproveNodeData;
import cc.flyflow.inner.api.dto.node.GroupApproveNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.SameAsStarter;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.inner.api.utils.NodeUtil;
import cc.flyflow.outer.api.constants.*;
import cc.flyflow.outer.api.dto.FlowSettingDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.flowable.engine.runtime.ActivityInstance;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.*;

@Component("coreGroupApproveNodeStrategy")
@Slf4j
public class GroupApproveNodeStrategy implements NodeStrategy, InitializingBean {

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.GROUP_APPROVAL.getValue());
    }

    /**
     * 返回执行人id列表
     *
     * @param execution
     * @param index
     * @return
     */
    @Override
    public List<String> resolveAssignee(DelegateExecution execution, Integer index) {


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        String executionId = execution.getId();


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String tenantId = execution.getTenantId();


        String flowId = entity.getProcessDefinitionKey();
        FlowElement flowNode = FlowableUtils.getFlowNode(entity.getProcessInstanceId(), entity.getActivityId());

        String nodeId = FlowableUtils.getNodeIdFromExtension(flowNode);

        String processInstanceId = entity.getProcessInstanceId();

        ExecutionEntityImpl parent = entity.getParent();

        if (parent.isMultiInstanceRoot()) {

            Object assignee = runtimeService.getVariableLocal(parent.getId(), ASSIGNEE_LIST);


            if (assignee != null) {
                return (List<String>) assignee;
            }
        }


        //执行人集合
        Set<String> assignSet = new LinkedHashSet<>();


        //发起人
        String rootUserId = FlowableUtils.getStartUserId(execution);

        //节点数据
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);

        Assert.notNull(node,"节点不能为空");
        GroupApproveNode groupApproveNode= (GroupApproveNode) node;
        SuperUserNode superUserNode =groupApproveNode.getGroupUserList().get(index);
        superUserNode.setNodeName(node.getNodeName());
        if (node != null) {

            Map<String, Object> variables = execution.getVariables();

            Integer assignedType = superUserNode.getAssignedType();

            //通过策略实现查询用户id的功能
            List<String> userIdList = AssignUserStrategyFactory.getUserIdList(superUserNode, rootUserId,
                    variables, tenantId, assignedType, processInstanceId, flowId, nodeId);


            //处理发起人和审批人一致的问题
            //跨租户的排除 因为 跨租户的 是指定人员 一般都一个
            if (!NodeTypeEnum.isCrossTenant(node.getType())) {
                handleSameAsStarter(userIdList, rootUserId, flowId, execution, node.getId(), node.getNodeName(), superUserNode);
            }

            //从上级节点驳回的节点
            Object rejectParentId = execution.getVariableLocal(NODE_JUMP_KEY_LOCAL);


            Map<String, Object> variablesLocal = execution.getVariablesLocal();
            StaticLog.info("当前节点是从：{}从节点：{} 驳回的 executionid:{} 执行本地变量：{}", nodeId, rejectParentId, execution.getId(),
                    JsonUtil.toJSONString(variablesLocal));

            //处理是否去重的问题

            //驳回的 不考虑
            if (CharSequenceUtil.isBlank(Convert.toStr(rejectParentId))) {
                //跨租户的排除 因为 跨租户的 是指定人员 一般都一个
                if (!NodeTypeEnum.isCrossTenant(node.getType())) {
                    handleSameAtFlow(userIdList, rootUserId, flowId, execution, node.getId(), node.getNodeName(), null);
                }
            }
            assignSet.addAll(userIdList);

        } else {
            //默认值
            throw new BusinessException("没有找到节点信息:"+nodeId);
        }

        if (CollUtil.isEmpty(assignSet)) {
            StaticLog.info("没有找到执行人 开始设置默认执行人");
            List<String> list = handleEmptyAssign(superUserNode, flowId, tenantId);
            StaticLog.info("设置默认执行人：{}", JsonUtil.toJSONString(list));
            if (CollUtil.isNotEmpty(list)) {
                assignSet.addAll(list);
            }
        }
        List<String> userIdList = null;
        if (node == null) {
            userIdList = new ArrayList<>(assignSet);
        } else {
            //设置代理人
            Object variableLocal = runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);
            Object mainNodeUniqueIdObj = runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);

            userIdList = handleAgentUser(node, assignSet, tenantId, flowId, processInstanceId, (String) variableLocal,(String) mainNodeUniqueIdObj);
        }


        if (entity.isMultiInstanceRoot()) {
            runtimeService.setVariableLocal(executionId, ASSIGNEE_LIST, userIdList);
            StaticLog.info("执行人变量存入到私有变量中:{}----{}", executionId, JsonUtil.toJSONString(userIdList));
        }

        return userIdList;
    }

    /**
     * 处理审批人和发起人一致的情况
     *
     * @param userIdList    已经计算出来的用户id列表
     * @param flowId
     * @param execution
     * @param mainNodeId
     * @param nodeName
     * @param superUserNode
     * @return
     */
    @Override
    public void handleSameAsStarter(List<String> userIdList, String rootUserId, String flowId,
                                    DelegateExecution execution, String mainNodeId, String nodeName, SuperUserNode superUserNode) {

        String processInstanceId = execution.getProcessInstanceId();
        String tenantId = execution.getTenantId();
        String executionId = execution.getId();


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        String nodeUniqueId = (String) runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);
        String mainNodeUniqueId = (String) runtimeService.getVariableLocal(executionId, MAIN_NODE_UNIQUE_ID);

        SameAsStarter sameAsStarter = superUserNode.getSameAsStarter();
        if (sameAsStarter != null && userIdList.contains(rootUserId)) {
            String handler = sameAsStarter.getHandler();
            if (CharSequenceUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_PASS, handler)) {
                userIdList.remove(rootUserId);

                //删除了发起人 ---保存一条已失效的记录
                saveRemovedUserToBiz(rootUserId, flowId, processInstanceId, superUserNode.getId(), tenantId, tenantId, nodeUniqueId, nodeName, mainNodeId, mainNodeUniqueId);


                //记录异常日志
                saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, superUserNode.getId(), tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_INGORE.getValue(), "不用处理", null, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);


            } else if (CharSequenceUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_ADMIN, handler)) {
                R<String> longR = BizHttpUtil.queryProcessAdmin(flowId, tenantId);
                String adminId = longR.getData();
                int index = userIdList.indexOf(rootUserId);
                userIdList.remove(rootUserId);
                if (CharSequenceUtil.isNotBlank(adminId) && !userIdList.contains(adminId)) {
                    userIdList.add(index, adminId);

                }

                //记录异常日志


                //查询用户id

                UserDto userDto = BizHttpUtil.queryUserInfo(adminId, tenantId);


                //记录异常日志
                saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, superUserNode.getId(), tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_ADMIN.getValue(), CharSequenceUtil.format("转交给流程管理员『{}』处理", userDto.getName()), adminId, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);

            } else if (CharSequenceUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_DEPT_LEADER, handler)) {
                int index = userIdList.indexOf(rootUserId);
                userIdList.remove(rootUserId);

                //删除了发起人 ---保存一条已失效的记录
                saveRemovedUserToBiz(rootUserId, flowId, processInstanceId, superUserNode.getId(), tenantId, tenantId, nodeUniqueId, nodeName, mainNodeId, mainNodeUniqueId);



                    //新增加的主管id
                    List<String> newAddDeptLeaderIdList = new ArrayList<>();
                    //去获取主管

                    Object deptId = execution.getVariable(START_USER_MAIN_DEPTID_KEY);


                    R<List<DeptDto>> r =
                            BizHttpUtil.queryParentDeptList(Convert.toStr(deptId), tenantId);

                    List<DeptDto> deptDtoList = r.getData();
                    if (CollUtil.isNotEmpty(deptDtoList)) {

                            DeptDto deptDto = deptDtoList.get(0);
                            List<String> leaderUserIdList = deptDto.getLeaderUserIdList();
                            if (CollUtil.isNotEmpty(leaderUserIdList)) {
                                for (String s : leaderUserIdList) {
                                    if (!userIdList.contains(s)) {
                                        userIdList.add(index, s);
                                        newAddDeptLeaderIdList.add(s);
                                    }
                                }

                        }
                    }

                    if (CollUtil.isNotEmpty(newAddDeptLeaderIdList)) {
                        //找到主管了
                        Map<String, UserDto> userDtoMap = BizHttpUtil.batchQueryUserList(newAddDeptLeaderIdList, tenantId).getData();
                        String collect = userDtoMap.values().stream().map(UserDto::getName).collect(Collectors.joining(StringPool.COMMA));
                        saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, superUserNode.getId(), tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_DEPT_LEADER.getValue(), CharSequenceUtil.format("转交给部门主管『{}』处理", collect), null, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);
                    } else {
                        saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, superUserNode.getId(), tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_DEPT_LEADER.getValue(), CharSequenceUtil.format("转交给部门主管处理"), null, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);
                    }



            } else if (CharSequenceUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_PARENT, handler)) {
                //直属领导处理
                int index = userIdList.indexOf(rootUserId);
                userIdList.remove(rootUserId);
                //删除了发起人 ---保存一条已失效的记录
                saveRemovedUserToBiz(rootUserId, flowId, processInstanceId, superUserNode.getId(), tenantId, tenantId, nodeUniqueId, nodeName, mainNodeId, mainNodeUniqueId);

                //去获取直属领导

                UserDto userDto = BizHttpUtil.queryUserInfo(rootUserId, tenantId);


                String parentId = userDto.getParentId();
                if (CharSequenceUtil.isNotBlank(parentId) && !userIdList.contains(parentId)) {
                    userIdList.add(index, parentId);


                    //记录异常日志
                    //查询直属领导的信息

                    UserDto parentUserDto = BizHttpUtil.queryUserInfo(parentId, tenantId);


                    saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, superUserNode.getId(), tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_PARENT.getValue(), CharSequenceUtil.format("转交给直属领导『{}』处理", parentUserDto.getName()), parentId, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);


                } else {
                    saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, superUserNode.getId(), tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_PARENT.getValue(), CharSequenceUtil.format("未查询到直属领导，不处理"), parentId, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);

                }


            }
        }
    }

    /**
     * 处理流程中人员去重的数据
     *
     * @param userIdList
     * @param rootUserId
     * @param flowId
     * @param execution
     * @param mainNodeId
     * @param nodeName
     * @param nodeId
     */
    @Override
    public void handleSameAtFlow(List<String> userIdList, String rootUserId, String flowId, DelegateExecution execution, String mainNodeId, String nodeName, String nodeId) {

        String processInstanceId = execution.getProcessInstanceId();
        String processTenantId = execution.getTenantId();
        String executionId = execution.getId();

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        String nodeUniqueId = (String) runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);
        String mainNodeUniqueId = (String) runtimeService.getVariableLocal(executionId, MAIN_NODE_UNIQUE_ID);

        //如果是驳回的情况 不处理去重
        FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(flowId, processTenantId).getData();
        FlowSettingDto.Distinct distinct = flowSettingDto.getDistinct();
        if (distinct != null && distinct.getEnable()) {

            List<String> existUserIdList = new ArrayList<>();
            for (String userId : userIdList) {
                //找出当前流程里 所有处理过的任务
                List<QueryUserApproveNodeData> taskDtos = FlowableUtils.queryApproveDataAtUnFinishedProcess(processInstanceId,
                        userId, processTenantId);


                if (!taskDtos.isEmpty()) {
                    //存在已经审批过的了
                    if (distinct.getValue() == FlyFlowConstant.ProcessSettingDistinctValueClass.ALL) {
                        existUserIdList.add(userId);
                    } else if (distinct.getValue() == FlyFlowConstant.ProcessSettingDistinctValueClass.CONTINUED) {
                        //判断上一个节点是否是审批节点 并且 也是同一个人

                        Node rootNode = ParamDataStoreFactory.getInstance().getNode(flowId,
                                START_NODE, processTenantId);
                        List<Node> parentNodeUntilRoot = new ArrayList<>();
                        NodeUtil.getParentNodeUntilRoot(rootNode, mainNodeId, parentNodeUntilRoot, false);

                        if (CollUtil.isNotEmpty(parentNodeUntilRoot)) {
                            //找到上面的第一个节点
                            Node node1 = parentNodeUntilRoot.get(0);
                            if (node1.getType().intValue() == NodeTypeEnum.APPROVAL.getValue()) {

                                //查询所有的节点id
                                List<ActivityInstance> activityInstanceList = runtimeService.createActivityInstanceQuery()
                                        .activityId(node1.getId())
                                        .processInstanceId(processInstanceId)
                                        .activityTenantId(processTenantId)
                                        .orderByActivityInstanceStartTime()
                                        .desc()
                                        .list();

                                if (CollUtil.isNotEmpty(activityInstanceList)) {
                                    //取最新的
                                    ActivityInstance activityInstance = activityInstanceList.get(0);

                                    HistoryService historyService = SpringUtil.getBean(HistoryService.class);
                                    //上级节点唯一id
                                    HistoricVariableInstance historicVariableInstance = historyService.createHistoricVariableInstanceQuery()
                                            .executionId(activityInstance.getExecutionId())
                                            .variableName(FlyFlowConstant.VariableKey.NODE_UNIQUE_ID)
                                            .singleResult();
                                    Object parentNodeUniqueIdObj = historicVariableInstance.getValue();

                                    //如果是审批节点
                                    //同一个执行人 同一个唯一id
                                    long count = taskDtos.stream()
                                            .filter(w -> w.getNodeId().equals(node1.getId()))
                                            .filter(w -> w.getAssign().equals(userId))
                                            .filter(w -> CharSequenceUtil.equals(w.getNodeUniqueId(), Convert.toStr(parentNodeUniqueIdObj)))
                                            .count();
                                    if (count > 0) {
                                        existUserIdList.add(userId);
                                    }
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
                    saveRemovedUserToBiz(s, flowId, processInstanceId, nodeId, processTenantId, processTenantId, nodeUniqueId, nodeName, mainNodeId, mainNodeUniqueId);

                    //记录异常日志
                    saveAssignUserExceptionRecord(s, flowId, processInstanceId, nodeId, processTenantId, ApproveAssignUserExceptionTypeEnum.APPROVE_DISTINCT_IGNORE.getValue(), CharSequenceUtil.format("在本流程已审批过，跳过本次审批"), null, ApproveAssignUserExceptionBizTypeEnum.DISTINCE_APPROVE.getValue(), processTenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);

                }
            }
            userIdList.removeAll(existUserIdList);
        }
    }



}

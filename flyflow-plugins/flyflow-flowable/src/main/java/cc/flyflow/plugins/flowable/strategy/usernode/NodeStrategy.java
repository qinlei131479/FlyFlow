package cc.flyflow.plugins.flowable.strategy.usernode;

import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Nobody;
import cc.flyflow.inner.api.dto.node.config.SameAsStarter;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.inner.api.dto.request.ProcessInstanceAssignUserExceptionRecordParamDto;
import cc.flyflow.inner.api.utils.NodeUtil;
import cc.flyflow.outer.api.constants.*;
import cc.flyflow.outer.api.dto.FlowSettingDto;
import cc.flyflow.outer.api.dto.ProcessInstanceAssignUserRecordParamDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.plugins.flowable.node.AssignUserStrategyFactory;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.plugins.flowable.vo.response.QueryUserApproveNodeData;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.flowable.engine.runtime.ActivityInstance;
import org.flowable.variable.api.history.HistoricVariableInstance;

import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.CROSS_ASSIGNEE_SPLIT_SYMBOL;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.*;

/**
 * 节点策略
 * @author xiaoge
 */
public interface NodeStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(Integer key) {
        NodeStrategyFactory.register(key, this);
    }

    /**
     * 返回执行人id列表
     *
     * @param execution
     * @param uIdex     索引  主要是针对分组审批  第几组的
     * @return
     */
    List<String> resolveAssignee(DelegateExecution execution, Integer uIdex);


    /**
     * 根据不同节点 处理发起人为空的场景
     *
     * @param node
     * @param flowId
     * @param tenantId
     * @return
     */
    default List<String> handleEmptyAssign(SuperUserNode node, String flowId, String tenantId) {
        Nobody nobody = node.getNobody();
        return FlowableUtils.handleNobodyAssign(nobody, flowId, tenantId, node);
    }

    /**
     * 处理审批人和发起人一致的情况
     *
     * @param userIdList 已经计算出来的用户id列表
     * @param flowId
     * @param execution
     * @param mainNodeId
     * @param nodeName
     * @return
     */
    default void handleSameAsStarter(List<String> userIdList, String rootUserId, String flowId,
                                     DelegateExecution execution, String mainNodeId, String nodeName, SameAsStarter sameAsStarter, String activityId) {


        if (sameAsStarter != null && userIdList.contains(rootUserId)) {


            String processInstanceId = execution.getProcessInstanceId();
            String tenantId = execution.getTenantId();
            String executionId = execution.getId();


            RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

            String nodeUniqueId = (String) runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);
            String mainNodeUniqueId = (String) runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);

            String handler = sameAsStarter.getHandler();
            if (CharSequenceUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_PASS, handler)) {
                userIdList.remove(rootUserId);

                //删除了发起人 ---保存一条已失效的记录
                saveRemovedUserToBiz(rootUserId, flowId, processInstanceId, activityId, tenantId, tenantId, nodeUniqueId, nodeName, mainNodeId, mainNodeUniqueId);


                //记录异常日志
                saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, activityId, tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_INGORE.getValue(), "不用处理", null, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);


            } else if (CharSequenceUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_ADMIN, handler)) {
                R<String> longR = BizHttpUtil.queryProcessAdmin(flowId, tenantId);
                String adminId = longR.getData();
                int index = userIdList.indexOf(rootUserId);
                userIdList.remove(rootUserId);
                if (CharSequenceUtil.isNotBlank(adminId) && !userIdList.contains(adminId)) {
                    userIdList.add(index, adminId);

                }
                //记录异常日志
                saveRemovedUserToBiz(rootUserId, flowId, processInstanceId, activityId, tenantId, tenantId, nodeUniqueId, nodeName, mainNodeId, mainNodeUniqueId);


                //查询用户id

                UserDto userDto = BizHttpUtil.queryUserInfo(adminId, tenantId);


                //记录异常日志
                saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, activityId, tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_ADMIN.getValue(), CharSequenceUtil.format("转交给流程管理员『{}』处理", userDto.getName()), adminId, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);

            } else if (CharSequenceUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_DEPT_LEADER, handler)) {
                int index = userIdList.indexOf(rootUserId);
                userIdList.remove(rootUserId);

                //删除了发起人 ---保存一条已失效的记录
                saveRemovedUserToBiz(rootUserId, flowId, processInstanceId, activityId, tenantId, tenantId, nodeUniqueId, nodeName, mainNodeId, mainNodeUniqueId);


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
                    saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, activityId, tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_DEPT_LEADER.getValue(), CharSequenceUtil.format("转交给部门主管『{}』处理", collect), null, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);
                } else {
                    saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, activityId, tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_DEPT_LEADER.getValue(), CharSequenceUtil.format("转交给部门主管处理"), null, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);
                }


            } else if (CharSequenceUtil.equals(FlyFlowConstant.UserTaskSameAsStarterHandler.TO_PARENT, handler)) {
                //直属领导处理
                int index = userIdList.indexOf(rootUserId);
                userIdList.remove(rootUserId);
                //删除了发起人 ---保存一条已失效的记录
                saveRemovedUserToBiz(rootUserId, flowId, processInstanceId, activityId, tenantId, tenantId, nodeUniqueId, nodeName, mainNodeId, mainNodeUniqueId);

                //去获取直属领导

                UserDto userDto = BizHttpUtil.queryUserInfo(rootUserId, tenantId);


                String parentId = userDto.getParentId();
                if (CharSequenceUtil.isNotBlank(parentId) && !userIdList.contains(parentId)) {
                    userIdList.add(index, parentId);


                    //记录异常日志
                    //查询直属领导的信息

                    UserDto parentUserDto = BizHttpUtil.queryUserInfo(parentId, tenantId);


                    saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, activityId, tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_PARENT.getValue(), CharSequenceUtil.format("转交给直属领导『{}』处理", parentUserDto.getName()), parentId, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);


                } else {
                    saveAssignUserExceptionRecord(rootUserId, flowId, processInstanceId, activityId, tenantId, ApproveAssignUserExceptionTypeEnum.SAME_AS_STATER_PARENT.getValue(), CharSequenceUtil.format("未查询到直属领导，不处理"), parentId, ApproveAssignUserExceptionBizTypeEnum.SAME_AS_STATER.getValue(), tenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);

                }


            }
        }

    }

    /**
     * 处理流程中人员去重的数据
     *
     * @param userIdList
     * @param flowId
     * @param execution
     * @param mainNodeId
     * @param nodeName
     * @param activityId
     */
    default void handleSameAtFlow(List<String> userIdList, String flowId,
                                  DelegateExecution execution, String mainNodeId, String nodeName, String activityId) {

        String processTenantId = execution.getTenantId();

        //如果是驳回的情况 不处理去重
        FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(flowId, processTenantId).getData();
        FlowSettingDto.Distinct distinct = flowSettingDto.getDistinct();
        if (distinct != null && distinct.getEnable()) {
            String processInstanceId = execution.getProcessInstanceId();
            String executionId = execution.getId();

            RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

            String nodeUniqueId = (String) runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);
            String mainNodeUniqueId = (String) runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);

            Assert.notBlank(nodeUniqueId, "节点唯一id不能为空");
            Assert.notBlank(mainNodeUniqueId, "主节点唯一id不能为空");


            //要排除的用户id列表
            List<String> existUserIdList = new ArrayList<>();
            for (String userId : userIdList) {
                //找出当前流程里 所有处理过的任务
                List<QueryUserApproveNodeData> taskDtoTemp = FlowableUtils.queryApproveDataAtUnFinishedProcess(processInstanceId, userId, processTenantId);
                //不能是同一个主节点的 比如分组审批  其他组审批过  跟本组没关系
                List<QueryUserApproveNodeData> taskList = taskDtoTemp.stream().filter(w -> !StrUtil.equalsAny(mainNodeUniqueId, w.getMainNodeUniqueId())).toList();

                if (!taskList.isEmpty()) {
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
                            Node parentFirstNode = parentNodeUntilRoot.get(0);
                            if (parentFirstNode.getType().intValue() == NodeTypeEnum.APPROVAL.getValue() || parentFirstNode.getType().intValue() == NodeTypeEnum.GROUP_APPROVAL.getValue()) {

                                //查询所有的节点id
                                List<ActivityInstance> activityInstanceList = runtimeService.createActivityInstanceQuery()
                                        .activityId(parentFirstNode.getId())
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
                                            .variableName(MAIN_NODE_UNIQUE_ID)
                                            .singleResult();
                                    Object parentNodeUniqueIdObj = historicVariableInstance.getValue();
                                    Assert.notBlank(Convert.toStr(parentNodeUniqueIdObj), "节点唯一id不能为空");

                                    //如果是审批节点
                                    //同一个执行人 同一个唯一id
                                    long count = taskList.stream()
                                            .filter(w -> w.getAssign().equals(userId))
                                            .filter(w -> CharSequenceUtil.equals(w.getMainNodeUniqueId(), Convert.toStr(parentNodeUniqueIdObj)))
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
                    saveRemovedUserToBiz(s, flowId, processInstanceId, activityId, processTenantId, processTenantId, nodeUniqueId, nodeName, mainNodeId, mainNodeUniqueId);

                    //记录异常日志
                    saveAssignUserExceptionRecord(s, flowId, processInstanceId, activityId, processTenantId, ApproveAssignUserExceptionTypeEnum.APPROVE_DISTINCT_IGNORE.getValue(), CharSequenceUtil.format("在本流程已审批过，跳过本次审批"), null, ApproveAssignUserExceptionBizTypeEnum.DISTINCE_APPROVE.getValue(), processTenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);

                }
                userIdList.removeAll(existUserIdList);
            }
        }
    }

    /**
     * 处理通用的发起人问题
     *
     * @param execution
     * @return
     */
    default List<String> resolveCommonAssignee(DelegateExecution execution) {


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String tenantId = execution.getTenantId();


        String flowId = entity.getProcessDefinitionKey();
        String activityId = entity.getActivityId();

        ExecutionEntityImpl parent = entity.getParent();

        if (parent.isMultiInstanceRoot()) {

            Object assignee = runtimeService.getVariableLocal(parent.getId(), ASSIGNEE_LIST);


            if (assignee != null) {
                return (List<String>) assignee;
            }
        }

        String mainNodeId = FlowableUtils.getNodeIdFromExtension(execution.getProcessInstanceId(), activityId);

        //节点数据
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, tenantId);

        Assert.notNull(node, "节点不能为空");
        SuperUserNode superUserNode = (SuperUserNode) node;

        return handleUserIdList(execution, superUserNode, activityId);
    }

    /**
     * 处理用户id列表
     * 判断是否有代理人等
     *
     * @param execution
     * @param superUserNode
     * @return
     */
    default List<String> handleUserIdList(DelegateExecution execution,
                                          SuperUserNode superUserNode, String activityId

    ) {
        Set<String> assignSet = new LinkedHashSet<>();
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        String executionId = execution.getId();
        //发起人
        String rootUserId = FlowableUtils.getStartUserId(execution);
        String tenantId = execution.getTenantId();

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;


        String flowId = entity.getProcessDefinitionKey();

        String processInstanceId = entity.getProcessInstanceId();


        ExecutionEntityImpl parent = entity.getParent();

        if (parent.isMultiInstanceRoot()) {

            Object assignee = runtimeService.getVariableLocal(parent.getId(), ASSIGNEE_LIST);


            if (assignee != null) {
                return (List<String>) assignee;
            }
        }

        {


            String mainNodeId = superUserNode.getId();


            Map<String, Object> variables = execution.getVariables();

            Integer assignedType = superUserNode.getAssignedType();

            //通过策略实现查询用户id的功能
            List<String> userIdList = AssignUserStrategyFactory.getUserIdList(superUserNode, rootUserId,
                    variables, tenantId, assignedType, processInstanceId, flowId, mainNodeId);


            //处理发起人和审批人一致的问题
            //跨租户的排除 因为 跨租户的 是指定人员 一般都一个
            if (!NodeTypeEnum.isCrossTenant(superUserNode.getType())) {
                handleSameAsStarter(userIdList, rootUserId, flowId, execution, mainNodeId, superUserNode.getNodeName(), superUserNode.getSameAsStarter(), activityId);
            }

            //从上级节点驳回的节点
            Object rejectParentId = execution.getVariableLocal(NODE_JUMP_KEY_LOCAL);


            //处理是否去重的问题

            //驳回的 不考虑
            if (CharSequenceUtil.isBlank(Convert.toStr(rejectParentId))) {
                // 只针对审批节点  和  分组审批
                if (superUserNode.getType().intValue() == NodeTypeEnum.APPROVAL.getValue() || superUserNode.getType().intValue() == NodeTypeEnum.GROUP_APPROVAL.getValue()) {
//                if (!NodeTypeEnum.isCrossTenant(superUserNode.getType())) {
                    handleSameAtFlow(userIdList, flowId, execution, mainNodeId, superUserNode.getNodeName(), activityId);
                }
            }
            assignSet.addAll(userIdList);

        }

        if (CollUtil.isEmpty(assignSet)) {
            StaticLog.info("没有找到执行人 开始设置默认执行人");
            List<String> list = handleEmptyAssign(superUserNode, flowId, tenantId);
            StaticLog.info("设置默认执行人：{}", JsonUtil.toJSONString(list));
            if (CollUtil.isNotEmpty(list)) {
                assignSet.addAll(list);
            }
        }

        //设置代理人

        List<String> userIdList = handleAgentUser(superUserNode.getId(), superUserNode.getNodeName(), superUserNode.getType(),
                assignSet, tenantId, flowId, processInstanceId,
                activityId, executionId);


        if (entity.isMultiInstanceRoot()) {
            runtimeService.setVariableLocal(executionId, ASSIGNEE_LIST, userIdList);
            StaticLog.info("执行人变量存入到私有变量中:{}----{}", executionId, JsonUtil.toJSONString(userIdList));
        }

        return userIdList;
    }

    /**
     * 处理代理人
     *
     * @param assignSet
     * @param processTenantId
     * @return
     */
    default List<String> handleAgentUser(String mainNodeId, String nodeName, Integer nodeType, Set<String> assignSet, String processTenantId, String flowId,
                                         String processInstanceId, String activityId, String executionId) {
        List<String> userIdList = new ArrayList<>(assignSet);

        StaticLog.info("设置执行人 assignSet={}", userIdList);
        if (CollUtil.isEmpty(assignSet)) {
            return userIdList;
        }
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        String nodeUniqueId = runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.NODE_UNIQUE_ID, String.class);
        String mainNodeUniqueId = runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID, String.class);
        Assert.notBlank(nodeUniqueId);
        Assert.notBlank(mainNodeUniqueId);
        //查看是否有代理人
        Map<String, String> agentMap = new HashMap<>();
        if (NodeTypeEnum.isCrossTenant(nodeType)) {
            //跨租户
            String s = userIdList.get(0);
            List<String> split = CharSequenceUtil.split(s, FlyFlowConstant.CROSS_ASSIGNEE_SPLIT_SYMBOL);

            Map<String, String> userMap = BizHttpUtil.queryAgentUserMap(CollUtil.newHashSet(split.get(1)), split.get(0));
            for (Map.Entry<String, String> entry : userMap.entrySet()) {
                agentMap.put(CharSequenceUtil.format("{}{}{}", split.get(0), CROSS_ASSIGNEE_SPLIT_SYMBOL, entry.getKey()), CharSequenceUtil.format("{}{}{}", split.get(0), CROSS_ASSIGNEE_SPLIT_SYMBOL, entry.getValue()));

            }

        } else {
            Map<String, String> userMap = BizHttpUtil.queryAgentUserMap(assignSet, processTenantId);
            agentMap.putAll(userMap);
        }

        for (Map.Entry<String, String> entry : agentMap.entrySet()) {
            //被代理人
            String key = entry.getKey();

            //代理人
            String value = entry.getValue();
            int index = userIdList.indexOf(key);

            //删除人员
            userIdList.remove(key);
            //添加一个被删除的记录
            if (NodeTypeEnum.isCrossTenant(nodeType)) {
                List<String> keySplit = CharSequenceUtil.split(key, CROSS_ASSIGNEE_SPLIT_SYMBOL);
                List<String> valueSplit = CharSequenceUtil.split(value, CROSS_ASSIGNEE_SPLIT_SYMBOL);
                saveRemovedUserToBiz(keySplit.get(1), flowId, processInstanceId, activityId, keySplit.get(0),
                        processTenantId, nodeUniqueId, nodeName, mainNodeId, mainNodeUniqueId);
                //添加代理记录
                //查询代理人信息
                UserDto userDto = BizHttpUtil.queryUserInfo(valueSplit.get(1), valueSplit.get(0));
                if (userDto != null) {
                    saveAssignUserExceptionRecord(keySplit.get(1), flowId, processInstanceId, activityId, processTenantId, ApproveAssignUserExceptionTypeEnum.USER_AGENT.getValue(), CharSequenceUtil.format("由代理人『{}』处理", userDto.getName()), processTenantId, ApproveAssignUserExceptionBizTypeEnum.AGENT_USER.getValue(), valueSplit.get(0), nodeUniqueId, mainNodeId, mainNodeUniqueId);
                }
            } else {
                saveRemovedUserToBiz(key, flowId, processInstanceId, activityId, processTenantId, processTenantId, nodeUniqueId, nodeName, mainNodeId, mainNodeUniqueId);
                //添加代理记录
                //查询代理人信息
                UserDto userDto = BizHttpUtil.queryUserInfo(value, processTenantId);
                if (userDto != null) {
                    saveAssignUserExceptionRecord(key, flowId, processInstanceId, activityId, processTenantId, ApproveAssignUserExceptionTypeEnum.USER_AGENT.getValue(), CharSequenceUtil.format("由代理人『{}』处理", userDto.getName()), value, ApproveAssignUserExceptionBizTypeEnum.AGENT_USER.getValue(), processTenantId, nodeUniqueId, mainNodeId, mainNodeUniqueId);
                }
            }


            if (assignSet.contains(value)) {
                //代理人已经是审批人了 那就不用管了
                continue;
            }


            userIdList.add(index, value);


        }

        if (CollUtil.isNotEmpty(agentMap)) {

            StaticLog.info("设置代理人之后  执行人assignSet={}", userIdList);

        }
        return userIdList;
    }

    default void saveRemovedUserToBiz(String userId, String flowId, String processInstanceId, String activityId,
                                      String tenantId, String processTenantId, String nodeUniqueId, String nodeName, String mainNodeId, String mainNodeUniqueId) {
        ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto = new ProcessInstanceAssignUserRecordParamDto();
        processInstanceAssignUserRecordParamDto.setFlowId(flowId);
        processInstanceAssignUserRecordParamDto.setProcessInstanceId(processInstanceId);

        processInstanceAssignUserRecordParamDto.setNodeId(activityId);
        processInstanceAssignUserRecordParamDto.setNodeUniqueId(nodeUniqueId);
        processInstanceAssignUserRecordParamDto.setUserId(userId);
        processInstanceAssignUserRecordParamDto.setTaskId(null);
        processInstanceAssignUserRecordParamDto.setNodeName(nodeName);

        processInstanceAssignUserRecordParamDto.setTenantId(tenantId);
        processInstanceAssignUserRecordParamDto.setProcessTenantId(processTenantId);
        processInstanceAssignUserRecordParamDto.setAuto(true);
        processInstanceAssignUserRecordParamDto.setMainNodeId(mainNodeId);
        processInstanceAssignUserRecordParamDto.setMainNodeUniqueId(mainNodeUniqueId);

        BizHttpUtil.addCanceledTask(processInstanceAssignUserRecordParamDto, tenantId);
    }

    default void saveAssignUserExceptionRecord(String userId, String flowId,
                                               String processInstanceId,
                                               String activityId,
                                               String processTenantId, int type,
                                               String content, String targetUserId,
                                               int bizType, String tenantId, String nodeUniqueId, String mainNodeId, String mainNodeUniqueId) {
        //记录异常日志
        ProcessInstanceAssignUserExceptionRecordParamDto processInstanceAssignUserExceptionRecordParamDto = new ProcessInstanceAssignUserExceptionRecordParamDto();
        processInstanceAssignUserExceptionRecordParamDto.setFlowId(flowId);
        processInstanceAssignUserExceptionRecordParamDto.setProcessInstanceId(processInstanceId);
        processInstanceAssignUserExceptionRecordParamDto.setNodeId(activityId);
        processInstanceAssignUserExceptionRecordParamDto.setUserId(userId);
        processInstanceAssignUserExceptionRecordParamDto.setTaskId(null);
        processInstanceAssignUserExceptionRecordParamDto.setTenantId(tenantId);
        processInstanceAssignUserExceptionRecordParamDto.setProcessTenantId(processTenantId);
        processInstanceAssignUserExceptionRecordParamDto.setType(type);
        processInstanceAssignUserExceptionRecordParamDto.setTenantId(tenantId);
        processInstanceAssignUserExceptionRecordParamDto.setContent(content);
        processInstanceAssignUserExceptionRecordParamDto.setBizType(bizType);
        processInstanceAssignUserExceptionRecordParamDto.setTargetUserId(targetUserId);
        processInstanceAssignUserExceptionRecordParamDto.setNodeUniqueId(nodeUniqueId);
        processInstanceAssignUserExceptionRecordParamDto.setMainNodeId(mainNodeId);
        processInstanceAssignUserExceptionRecordParamDto.setMainNodeUniqueId(mainNodeUniqueId);
        BizHttpUtil.addAssignUserExceptionRecord(processInstanceAssignUserExceptionRecordParamDto, tenantId);
    }
}

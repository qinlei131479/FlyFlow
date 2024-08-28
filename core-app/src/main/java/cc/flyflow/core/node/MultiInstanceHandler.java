package cc.flyflow.core.node;

import cc.flyflow.common.constants.ApproveResultEnum;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.FlowSettingDto;
import cc.flyflow.common.dto.ProcessInstanceAssignUserRecordParamDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TaskDto;
import cc.flyflow.common.dto.flow.Nobody;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.SameAsStarter;
import cc.flyflow.common.dto.flow.node.*;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.flow.node.parent.SuperUserRootNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.dto.third.UserPropertyDto;
import cc.flyflow.common.utils.FlowUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.NodeUtil;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.common.constants.FlyFlowConstant.RedisKeyClass.APPROVE_ASSIGNEE;
import static cc.flyflow.common.constants.FlyFlowConstant.RedisKeyClass.HANDLE_ASSIGNEE;
import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.*;

/**
 * 多实例任务处理
 */
@Component("multiInstanceHandler")
@Slf4j
public class MultiInstanceHandler {

    @Resource
    private RedisTemplate redisTemplate;

    /**
     * 处理办理节点的人员
     * @param execution
     * @return
     */
    public List<String> resolveHandleAssignee(DelegateExecution execution) {
        String executionId = execution.getId();
        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String tenantId = execution.getTenantId();


        String flowId = entity.getProcessDefinitionKey();
        String nodeId = entity.getActivityId();
        String processInstanceId = entity.getProcessInstanceId();

        ExecutionEntityImpl parent = entity.getParent();

        String redisKey = StrUtil.format(HANDLE_ASSIGNEE, execution.getProcessInstanceId());
        if (parent.isMultiInstanceRoot()) {
            //判断在redis中缓存
            HashOperations hashOperations = redisTemplate.opsForHash();
            Object o = hashOperations.get(redisKey, parent.getId());
            log.info("上级id：{} redis存储的执行人：{}", parent.getId(), o);
//            if (o == null) {
//                //从数据库查询
//                String s = ParamDataStoreFactory.getInstance().get(redisKey, parent.getId(), tenantId);
//                if (StrUtil.isNotBlank(s)) {
//                    o = JsonUtil.parseArray(s, String.class);
//                    //再存入redis
//                    hashOperations.put(redisKey, parent.getId(), s);
//                }
//
//            }
            if (o != null) {
                return JsonUtil.toList(String.class, o);
            }
        }


        //执行人集合
        Set<String> assignSet = new LinkedHashSet<>();


        //发起人
        String rootUserId = FlowableUtils.getStartUserId(execution);

        //节点数据
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);
        if (node != null) {


            SuperUserNode superUserNode = (SuperUserNode) node;

            Map<String, Object> variables = execution.getVariables();

            Integer assignedType = superUserNode.getAssignedType();

            //通过策略实现查询用户id的功能
            List<String> userIdList = AssignUserStrategyFactory.getUserIdList(node, rootUserId,
                    variables, tenantId, assignedType, processInstanceId, flowId);






            assignSet.addAll(userIdList);

        } else {
            //默认值
            log.error("设置执行人没有找到节点");
        }

        if (CollUtil.isEmpty(assignSet)) {
            log.info("没有找到执行人 开始设置默认执行人");
            List<String> list = handleEmptyAssign(node, flowId, tenantId);
            log.info("设置默认执行人：{}", JsonUtil.toJSONString(list));
            if (CollUtil.isNotEmpty(list)) {
                assignSet.addAll(list);
            }
        }

        log.info("设置执行人 assignSet={}", assignSet);
        if (entity.isMultiInstanceRoot()) {
            HashOperations hashOperations = redisTemplate.opsForHash();
            hashOperations.put(redisKey, executionId, JsonUtil.toJSONString(assignSet));

            //存储到db
            ParamDataStoreFactory.getInstance().saveAll(redisKey, executionId, JsonUtil.toJSONString(assignSet), tenantId);
        }

        ArrayList<String> strings = new ArrayList<>(assignSet);
        return strings;

    }

    /**
     * 审批人节点
     * 处理执行人
     *
     * @param execution
     * @return 审批人的id列表 记得去重
     */
    public List<String> resolveAssignee(DelegateExecution execution) {
        String executionId = execution.getId();
        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String tenantId = execution.getTenantId();


        String flowId = entity.getProcessDefinitionKey();
        String nodeId = entity.getActivityId();
        String processInstanceId = entity.getProcessInstanceId();

        ExecutionEntityImpl parent = entity.getParent();

        String redisKey = StrUtil.format(APPROVE_ASSIGNEE, execution.getProcessInstanceId());
        if (parent.isMultiInstanceRoot()) {
            //判断在redis中缓存
            HashOperations hashOperations = redisTemplate.opsForHash();
            Object o = hashOperations.get(redisKey, parent.getId());
            log.info("上级id：{} redis存储的执行人：{}", parent.getId(), o);
//            if (o == null) {
//                //从数据库查询
//                String s = ParamDataStoreFactory.getInstance().get(redisKey, parent.getId(), tenantId);
//                if (StrUtil.isNotBlank(s)) {
//                    o = JsonUtil.parseArray(s, String.class);
//                    //再存入redis
//                    hashOperations.put(redisKey, parent.getId(), s);
//                }
//
//            }
            if (o != null) {
                return JsonUtil.toList(String.class, o);
            }
        }


        //执行人集合
        Set<String> assignSet = new LinkedHashSet<>();


        //发起人
        String rootUserId = FlowableUtils.getStartUserId(execution);

        //节点数据
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);
        if (node != null) {

            String flowUniqueId = FlowableUtils.getFlowUniqueId(nodeId, flowId, processInstanceId, tenantId);

            SuperUserNode superUserNode = (SuperUserNode) node;

            Map<String, Object> variables = execution.getVariables();

            Integer assignedType = superUserNode.getAssignedType();

            //通过策略实现查询用户id的功能
            List<String> userIdList = AssignUserStrategyFactory.getUserIdList(node, rootUserId,
                    variables, tenantId, assignedType, processInstanceId, flowId);



            //处理发起人和审批人一致的问题

            if (node instanceof ApproveNode) {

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


            //从上级节点驳回的节点
            Object rejectParentId = execution.getVariableLocal(NODE_JUMP_KEY_LOCAL);


            Map<String, Object> variablesLocal = execution.getVariablesLocal();
            log.info("当前节点是从：{}从节点：{} 驳回的 executionid:{} 执行本地变量：{}",nodeId,rejectParentId,execution.getId(),
                    JsonUtil.toJSONString(variablesLocal));

            //处理是否去重的问题

            if (StrUtil.isBlank(Convert.toStr(rejectParentId))) {
                //如果是驳回的情况 不处理去重
                FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(flowId, entity.getTenantId()).getData();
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
                                log.info("上级所有的节点：{}", parentNodeUntilRoot.stream().map(w -> w.getId()).collect(Collectors.toList()));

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
            assignSet.addAll(userIdList);

        } else {
            //默认值
            log.error("设置执行人没有找到节点");
        }

        if (CollUtil.isEmpty(assignSet)) {
            log.info("没有找到执行人 开始设置默认执行人");
            List<String> list = handleEmptyAssign(node, flowId, tenantId);
            log.info("设置默认执行人：{}", JsonUtil.toJSONString(list));
            if (CollUtil.isNotEmpty(list)) {
                assignSet.addAll(list);
            }
        }

        log.info("设置执行人 assignSet={}", assignSet);
        if (entity.isMultiInstanceRoot()) {
            HashOperations hashOperations = redisTemplate.opsForHash();
            hashOperations.put(redisKey, executionId, JsonUtil.toJSONString(assignSet));

            //存储到db
            ParamDataStoreFactory.getInstance().saveAll(redisKey, executionId, JsonUtil.toJSONString(assignSet), tenantId);
        }

        ArrayList<String> strings = new ArrayList<>(assignSet);
        return strings;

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

    private List<String> handleEmptyAssign(Node node, String flowId, String tenantId) {

        Nobody nobody = null;

        if (node instanceof ApproveNode) {
            ApproveNode approveNode = (ApproveNode) node;
            nobody = approveNode.getNobody();
        }
        if (node instanceof HandleNode) {
            HandleNode approveNode = (HandleNode) node;
            nobody = approveNode.getNobody();
        }
        if (node instanceof SignContractNode) {
            SignContractNode signContractNode = (SignContractNode) node;
            nobody = signContractNode.getNobody();

        }
        return FlowableUtils.handleNobodyAssign(nobody, flowId, tenantId);
    }


    /**
     * 处理子流程
     *
     * @param execution
     * @return
     */
    public List resolveCallActivity(DelegateExecution execution, String nodeId) {
        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String flowId = entity.getProcessDefinitionKey();

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());

        SubProcessNode subProcessNode = (SubProcessNode) node;

        Integer multipleMode = subProcessNode.getMultipleMode();


        //数字表单

        if (FlyFlowConstant.SubProcessMultipleMode.FORM_NUMBER == multipleMode.intValue()) {
            Object variable = execution.getVariable(subProcessNode.getMultipleModeValue().toString());
            if (variable == null) {
                return new ArrayList<>();
            }

            int num = Convert.toInt(variable);
            List<String> list = new ArrayList<>();

            for (int k = 0; k < num; k++) {
                list.add("");
            }
            return list;
        }
        //多表单
        if (FlyFlowConstant.SubProcessMultipleMode.FORM_MULTIPLE == multipleMode.intValue()) {

            Object variable = execution.getVariable(subProcessNode.getMultipleModeValue().toString());
            if (variable == null) {
                return new ArrayList<>();
            }
            List<?> list = JsonUtil.toList(
                    variable);

            return list;
        }
        //角色
        if (FlyFlowConstant.SubProcessMultipleMode.ROLE == multipleMode.intValue()) {

            Object multipleModeValue = subProcessNode.getMultipleModeValue();
            List<NodeUser> nodeUserList = JsonUtil.parseArray(JsonUtil.toJSONString(multipleModeValue), NodeUser.class);
            List<String> roleIdList = nodeUserList.stream().map(NodeUser::getId).collect(Collectors.toList());

            List<UserPropertyDto> userPropertyDtoList = BizHttpUtil.queryUserPropertyListByRoleIdList(roleIdList,
                    execution.getTenantId()).getData();

            List<NodeUser> nodeUserRoleList = new ArrayList<>();

            for (String roleId : roleIdList) {
                List<UserPropertyDto> dtoList = userPropertyDtoList.stream().filter(w -> StrUtil.equals(w.getRoleId(), roleId)).collect(Collectors.toList());
                for (UserPropertyDto userPropertyDto : dtoList) {
                    String userId = userPropertyDto.getUserId();
                    boolean anyMatch = nodeUserRoleList.stream().anyMatch(w -> StrUtil.equals(w.getId(), userId));
                    if (anyMatch) {
                        continue;
                    }

                    NodeUser nodeUser =
                            NodeUser.builder().id(userId).name(userPropertyDto.getUserName()).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                    nodeUserRoleList.add(nodeUser);
                }
            }

            List list = new ArrayList();
            for (NodeUser nodeUser : nodeUserRoleList) {
                list.add(BeanUtil.beanToMap(nodeUser));
            }
            return list;
        }
        return new ArrayList();

    }

    /**
     * 处理发起人用户任务
     * 默认情况下自动完成
     *
     * @param execution
     * @return
     */
    @Deprecated
    public List<String> resolveStarAssignee(DelegateExecution execution) {

        return resolveRootNodeAssignee(execution);

    }

    public List<String> resolveRootNodeAssignee(DelegateExecution execution) {


        List<String> assignList = new ArrayList<>();

        String startUserId = FlowableUtils.getStartUserId(execution);


        assignList.add(startUserId);

        return assignList;

    }

    /**
     * 处理发抢单人用户任务
     * 默认情况下自动完成
     *
     * @param execution
     * @return
     */
    public List<String> resolveClaimAssignee(DelegateExecution execution) {


        String tenantId = execution.getTenantId();
        String currentActivityId = execution.getCurrentActivityId();
        String processDefinitionId = execution.getProcessDefinitionId();
        String processInstanceId = execution.getProcessInstanceId();
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, currentActivityId, tenantId);
        ClaimNode claimNode = (ClaimNode) node;
        Map<String, Object> variables = execution.getVariables();

        //发起人
        String rootUserId = FlowUtil.getStartUserId(variables);


        Integer assignedType = claimNode.getAssignedType();

        List<String> userIdList = AssignUserStrategyFactory.getUserIdList(node, rootUserId,
                variables, tenantId, assignedType, processInstanceId, flowId);

        if (CollUtil.isEmpty(userIdList)) {
            //抢单人没有 直接指派
            List<String> nobodyUserIdList = FlowableUtils.handleNobodyAssign(claimNode.getNobody(), flowId,
                    tenantId);
            if (CollUtil.isNotEmpty(nobodyUserIdList)) {

                return nobodyUserIdList;

            } else if (StrUtil.equals(claimNode.getNobody().getHandler(),
                    FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_PASS)) {
                return new ArrayList<>();
            }
        }


        List<String> assignList = new ArrayList<>();
        assignList.add(null);
        return assignList;

    }


    /**
     * 会签或者或签完成条件检查
     *
     * @param execution
     */
    public boolean completionCondition(DelegateExecution execution) {


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;


        log.info("开始检查会签或者或签完成条件检查 {}是否是多实例根节点:{}", entity.getId(), entity.isMultiInstanceRoot());


        String flowId = entity.getProcessDefinitionKey();

        UserTask flowNode = (UserTask) FlowableUtils.getFlowNode(execution.getProcessInstanceId(), entity.getActivityId());
        String nodeId = FlowableUtils.getNodeIdFromExtension(flowNode);


        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());
        SuperUserRootNode superUserRootNode = (SuperUserRootNode) node;
        Integer multipleMode = superUserRootNode.getMultipleMode();
        BigDecimal completeRate = superUserRootNode.getCompleteRate();


        //实例总数
        int nrOfInstances = (int) execution.getVariable("nrOfInstances");
        //完成的实例数
        int nrOfCompletedInstances = (int) execution.getVariable("nrOfCompletedInstances");


        //完成比例
        BigDecimal modePercentage = BigDecimal.valueOf(100);
        if (completeRate != null) {
            modePercentage = completeRate;
        }
        log.info("当前节点完成实例数：{}  总实例数:{} 需要完成比例:{}", nrOfCompletedInstances, nrOfInstances, modePercentage);


        int okNum = 0;
        int failNum = 0;
        List<? extends DelegateExecution> executionList = execution.getExecutions();


        for (DelegateExecution delegateExecution : executionList) {
            Boolean variableLocal = delegateExecution.getVariableLocal(APPROVE_RESULT, Boolean.class);
            if (variableLocal != null && variableLocal) {
                okNum++;
            }
            if (variableLocal != null && !variableLocal) {
                failNum++;
            }
        }

        log.debug("okNum:{} failNum:{}", okNum, failNum);


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ONE
        ) {
            //或签
            if (okNum > 0) {
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.PASS.getValue());

                return true;
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.REFUSE.getValue());

                return true;
            }

            return false;
        }
        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT
        ) {
            //顺签
            if (failNum > 0) {
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.REFUSE.getValue());

                return true;
            }
            if (nrOfCompletedInstances == nrOfInstances) {
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.PASS.getValue());

                return true;
            }

            return false;
        }


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME

        ) {


            //会签
            if (Convert.toBigDecimal(okNum * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {
                entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                        ApproveResultEnum.PASS.getValue());
                return true;
            } else {
                //如果剩余的数量不可能达到比例 也结束了
                if (Convert.toBigDecimal((nrOfInstances - nrOfCompletedInstances + okNum) * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) < 0) {

                    entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.REFUSE.getValue());

                    return true;
                }

                if (nrOfCompletedInstances == nrOfInstances) {
                    //未满足条件
                    entity.setVariable(StrUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                            ApproveResultEnum.REFUSE.getValue());


                    return true;
                }


                return false;
            }

        }


        return false;
    }

    /**
     * 经办节点完成条件检查
     * @param execution
     * @return
     */
    public boolean completionConditionOfHandle(DelegateExecution execution) {


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;



        String flowId = entity.getProcessDefinitionKey();

        UserTask flowNode = (UserTask) FlowableUtils.getFlowNode(execution.getProcessInstanceId(), entity.getActivityId());
        String nodeId = FlowableUtils.getNodeIdFromExtension(flowNode);


        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());
        SuperUserRootNode superUserRootNode = (SuperUserRootNode) node;
        Integer multipleMode = superUserRootNode.getMultipleMode();
        BigDecimal completeRate = superUserRootNode.getCompleteRate();


        //实例总数
        int nrOfInstances = (int) execution.getVariable("nrOfInstances");
        //完成的实例数
        int nrOfCompletedInstances = (int) execution.getVariable("nrOfCompletedInstances");


        //完成比例
        BigDecimal modePercentage = BigDecimal.valueOf(100);
        if (completeRate != null) {
            modePercentage = completeRate;
        }
        log.info("当前节点完成实例数：{}  总实例数:{} 需要完成比例:{}", nrOfCompletedInstances, nrOfInstances, modePercentage);


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ONE
        ) {
            //或签
            if (nrOfCompletedInstances > 0) {


                return true;
            }

            return false;
        }
        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT
        ) {
            //顺签

            if (nrOfCompletedInstances == nrOfInstances) {


                return true;
            }

            return false;
        }


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME

        ) {


            //会签
            if (Convert.toBigDecimal(nrOfCompletedInstances * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) >= 0) {

                return true;
            } else {
                //如果剩余的数量不可能达到比例 也结束了
                if (Convert.toBigDecimal((nrOfInstances - nrOfCompletedInstances + nrOfCompletedInstances) * 100).compareTo(Convert.toBigDecimal(nrOfInstances).multiply(modePercentage)) < 0) {



                    return true;
                }

                if (nrOfCompletedInstances == nrOfInstances) {
                    //未满足条件


                    return true;
                }


                return false;
            }

        }


        return false;
    }

    /**
     * 发起人节点
     *
     * @param execution
     * @return
     */
    public boolean completionConditionAtRoot(DelegateExecution execution) {

        return true;
    }

    /**
     * 签署合同会签或者或签完成条件检查
     *
     * @param execution
     */
    public boolean completionConditionAtSignContract(DelegateExecution execution) {

        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;
        String flowId = entity.getProcessDefinitionKey();

        UserTask flowNode = (UserTask) FlowableUtils.getFlowNode(execution.getProcessInstanceId(), entity.getActivityId());
        String nodeId = FlowableUtils.getNodeIdFromExtension(flowNode);


        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, execution.getTenantId());

        SignContractNode signContractNode = (SignContractNode) node;

        Integer multipleMode = signContractNode.getMultipleMode();

        //实例总数
        int nrOfInstances = (int) execution.getVariable("nrOfInstances");
        //完成的实例数
        int nrOfCompletedInstances = (int) execution.getVariable("nrOfCompletedInstances");


        //完成比例
        BigDecimal modePercentage = BigDecimal.valueOf(100);
        if (signContractNode.getCompleteRate() != null) {
            modePercentage = signContractNode.getCompleteRate();
        }
        log.debug("当前节点完成实例数：{}  总实例数:{} 需要完成比例:{}", nrOfCompletedInstances, nrOfInstances, modePercentage);


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ONE
        ) {
            //或签


            return true;

        }
        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT
        ) {
            //顺签

            if (nrOfCompletedInstances == nrOfInstances) {


                return true;
            }

            return false;
        }


        if (
                multipleMode.intValue() == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME

        ) {


            //会签


            if (nrOfCompletedInstances == nrOfInstances) {


                return true;
            }


            return false;


        }


        return false;
    }
}

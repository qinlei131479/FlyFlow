package cc.flyflow.biz.strategy.node;

import cc.flyflow.biz.constants.NodeFormatUserVoStatusEnum;
import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.entity.ProcessInstanceAssignUserExceptionRecord;
import cc.flyflow.biz.entity.ProcessInstanceAssignUserRecord;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategyFactory;
import cc.flyflow.biz.utils.BizNodeUtil;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.biz.vo.ProcessFormatNodeApproveDescVo;
import cc.flyflow.biz.vo.node.NodeFormatUserCombineVo;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.inner.api.api.biz.BizApi;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Nobody;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.*;
import cc.flyflow.outer.api.dto.SimpleApproveDescDto;
import cc.flyflow.outer.api.dto.TaskResultDto;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.dto.third.UserPropertyDto;
import cc.flyflow.outer.api.utils.DateUtil;
import cc.flyflow.outer.api.utils.FlowCollUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.CROSS_ASSIGNEE_SPLIT_SYMBOL;

/**
 * 节点策略
 *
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
     * 处理节点基础信息
     *
     * @param nodeShowVo        显示的节点对象
     * @param node              业务节点
     * @param processInstanceId 流程实例id
     */
    default void handleNodeBaseInfo(NodeShowVo nodeShowVo, Node node, String processInstanceId) {

    }

    /**
     *
     * @param paramMap
     * @param mainNodeId
     * @param processInstanceId
     * @param node
     * @param nodeVo
     * @param selectUserNodeIdList
     * @param flowId
     * @param tenantId
     * @param processTenantId
     * @param currentTaskId                 当前任务id
     * @param currentMainNodeIdOfTask       当前任务所属的节点id
     * @param currentNodeUniqueIdOfTask     当前任务所属的节点唯一id 比如驳回再审批  节点id一样 当时这个字段不一样
     * @param currentNodeIdOfTask
     * @param currentMainNodeUniqueIdOfTask
     */
    void handleNodeShow(Map<String, Object> paramMap, String mainNodeId,
                        String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList,
                        String flowId, String tenantId,
                        String processTenantId, String currentTaskId, String currentMainNodeIdOfTask, String currentNodeUniqueIdOfTask, String currentNodeIdOfTask, String currentMainNodeUniqueIdOfTask);

    /**
     * 处理用户相关节点
     *
     * @param nodeShowVo
     * @param selectUserNodeIdList
     * @param paramMap
     * @param processInstanceId
     * @param type
     * @param flowId
     * @param tenantId
     * @param processTenantId
     * @param mainNodeId
     * @param nodeId
     * @param mainNodeUniqueId
     * @param nodeUniqueId
     */
    default void handleUserNode(SuperUserNode superUserNode, NodeShowVo nodeShowVo, List<String> selectUserNodeIdList,
                                Map<String, Object> paramMap,
                                String processInstanceId,
                                int type,
                                String flowId,
                                String tenantId,
                                String processTenantId,
                                String mainNodeId,
                                String nodeId,
                                String mainNodeUniqueId,
                                String nodeUniqueId) {

        nodeShowVo.setSelectUser(false);


        //是否需要选择用户
        boolean selectUser = selectUserNodeIdList.contains(mainNodeId);
        nodeShowVo.setSelectUser(selectUser);
        if (selectUser) {
            nodeShowVo.setMultiple(superUserNode.getMultiple());
        }


        //数据库存储的用户任务数量
        long dbAssignUserNum = 0;
        if (CharSequenceUtil.isAllNotBlank(processInstanceId, mainNodeUniqueId)) {
            //抢单节点 可能没有数据
            List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = ThreadLocalBizUtil.getProcessInstanceAssignUserRecordList();
            dbAssignUserNum = processInstanceAssignUserRecordList.stream()
                    .filter(w -> BizNodeUtil.getFinalNodeIdList(mainNodeId).contains(w.getMainNodeId()))
                    .filter(w -> CharSequenceUtil.equals(w.getMainNodeUniqueId(), mainNodeUniqueId))
                    .count();
        }

        // 用户列表
        if (CharSequenceUtil.isAllNotBlank(processInstanceId, mainNodeUniqueId) &&
                (type == NodeTypeEnum.CLAIM.getValue()) && dbAssignUserNum > 0) {
            //当前是抢单节点 有办理人了
            NodeFormatUserCombineVo nodeFormatUserCombineVo = buildApproveDesc(processInstanceId, mainNodeUniqueId, mainNodeId, nodeId);

            nodeShowVo.setNodeFormatUserCombineVo(nodeFormatUserCombineVo);
        } else if (CharSequenceUtil.isAllNotBlank(processInstanceId, mainNodeUniqueId) &&
                (type == NodeTypeEnum.CLAIM.getValue()) && dbAssignUserNum == 0) {
            //当前是抢单节点 没有办理人
            List<NodeFormatUserVo> formatUserVoList = buildNoExecutionNodeInfo(superUserNode, paramMap, processInstanceId, flowId, tenantId, processTenantId, mainNodeId);
            //先查询出子级的执行id
            List<String> taskIdList = CoreHttpUtil.getTaskIdByNodeUniqueId(processInstanceId, nodeUniqueId).getData();

            //构建评论信息
            List<ProcessFormatNodeApproveDescVo> approveDescList = new ArrayList<>();

            if (CollUtil.isNotEmpty(taskIdList)) {
                approveDescList = buildUserDesc(CollUtil.newHashSet(taskIdList));

            }
            nodeShowVo.setNodeFormatUserCombineVo(new NodeFormatUserCombineVo(formatUserVoList, approveDescList));
        } else if (CharSequenceUtil.isAllNotBlank(processInstanceId, mainNodeUniqueId) &&
                (type != NodeTypeEnum.CLAIM.getValue())) {

            if (type == NodeTypeEnum.APPROVAL.getValue()
                    || type == NodeTypeEnum.VOTE.getValue()
                    || type == NodeTypeEnum.HANDLE.getValue()
                    || type == NodeTypeEnum.CROSS_TENANT_HANDLE.getValue()
                    || type == NodeTypeEnum.GROUP_APPROVAL.getValue()
                    || type == NodeTypeEnum.CROSS_TENANT_APPROVAL.getValue()) {
                NodeFormatUserCombineVo nodeFormatUserCombineVo = buildApproveDesc(processInstanceId, mainNodeUniqueId, mainNodeId, nodeId);
                nodeShowVo.setNodeFormatUserCombineVo(nodeFormatUserCombineVo);
            }


            //构建异常记录显示
            List<NodeShowVo.AssignUserExceptionRecord> assignUserExceptionRecords = buildApproveException(mainNodeId, mainNodeUniqueId, nodeId, processInstanceId, nodeShowVo);

            NodeFormatUserCombineVo nodeFormatUserCombineVo = nodeShowVo.getNodeFormatUserCombineVo();
            if (nodeFormatUserCombineVo == null) {
                nodeFormatUserCombineVo = new NodeFormatUserCombineVo();
                nodeFormatUserCombineVo.setAssignUserExceptionRecordList(assignUserExceptionRecords);
                nodeShowVo.setNodeFormatUserCombineVo(nodeFormatUserCombineVo);
            } else {
                nodeFormatUserCombineVo.setAssignUserExceptionRecordList(assignUserExceptionRecords);
            }
        } else {

            List<NodeFormatUserVo> formatUserVoList = buildNoExecutionNodeInfo(superUserNode, paramMap, processInstanceId, flowId, tenantId, processTenantId, mainNodeId);
            nodeShowVo.setNodeFormatUserCombineVo(new NodeFormatUserCombineVo(formatUserVoList, new ArrayList<>()));

        }

    }


    //未执行的
    default List<NodeFormatUserVo> buildNoExecutionNodeInfo(SuperUserNode superUserNode, Map<String, Object> paramMap, String processInstanceId,
                                                            String flowId, String tenantId, String processTenantId, String mainNodeId) {

        List<NodeFormatUserVo> nodeFormatUserVoList = new ArrayList<>();

        ApprovalNodeAssignedTypeStrategy strategy =
                ApprovalNodeAssignedTypeStrategyFactory.getStrategy(superUserNode.getAssignedType());
        if (strategy != null) {
            List<NodeUser> nodeUserList = strategy.handle(superUserNode, processInstanceId, paramMap, flowId, tenantId, processTenantId, mainNodeId);

            if (CollUtil.isEmpty(nodeUserList)) {
                //没有处理人
                //走审批人为空策略
                Nobody nobody = superUserNode.getNobody();


                if (nobody != null) {
                    String handler = nobody.getHandler();

                    if (CharSequenceUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_ADMIN)) {
                        //指派给管理员
                        BizApi remoteService = SpringUtil.getBean(BizApi.class);
                        String adminId = remoteService.queryProcessAdmin(flowId).getData();

                        NodeUser nodeUser =
                                NodeUser.builder().id(adminId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                        nodeUserList.add(nodeUser);
                    }

                    if (CharSequenceUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_USER)) {
                        //指定用户

                        NodeUser nodeUser = nobody.getAssignedUser().get(0);


                        nodeUserList.add(nodeUser);

                    }
                }


            }
            List<NodeFormatUserVo> nodeFormatUserVos = buildBatchUser(nodeUserList,
                    false, processTenantId, true);
            nodeFormatUserVoList.addAll(nodeFormatUserVos);
        }

        return nodeFormatUserVoList;
    }

    /**
     * 批量构建用户id
     *
     * @param nodeUserList
     * @param distinct
     * @return
     */
    default List<String> buildBatchUserIdList(List<NodeUser> nodeUserList, boolean distinct) {

        if (CollUtil.isEmpty(nodeUserList)) {
            return new ArrayList<>();
        }

        //部门id
        List<String> deptIdList = nodeUserList.stream().filter(w -> CharSequenceUtil.equals(w.getType(),
                NodeUserTypeEnum.DEPT.getValue())).map(NodeUser::getId).collect(Collectors.toList());

        BizApi iRemoteService = SpringUtil.getBean(BizApi.class);


        //每个部门下的用户id集合
        Map<String, List<String>> deptUserIdMap = new HashMap<>();

        if (CollUtil.isNotEmpty(deptIdList)) {

            Set<String> deptIdSet = new LinkedHashSet<>(deptIdList);

            //要查询下级的部门
            List<String> queryChildrenDeptIdList = new ArrayList<>();

            for (NodeUser nodeUser : nodeUserList) {
                //找出来包含子级的
                if (CharSequenceUtil.equals(nodeUser.getType(), NodeUserTypeEnum.DEPT.getValue()) && nodeUser.getContainChildrenDept().booleanValue()) {
                    queryChildrenDeptIdList.add(nodeUser.getId());
                }
            }


            Map<String, List<DeptDto>> childrenDeptMap =
                    iRemoteService.batchQueryChildDeptList(queryChildrenDeptIdList).getData();
            for (Map.Entry<String, List<DeptDto>> entry : childrenDeptMap.entrySet()) {
                Set<String> collect = entry.getValue().stream().map(DeptDto::getId).collect(Collectors.toSet());
                deptIdSet.addAll(collect);
            }


            List<String> queryUserDeptIdList = new ArrayList<>(deptIdSet);


            //查询用户id
            List<UserPropertyDto> userPropertyDtoList =
                    iRemoteService.queryUserPropertyListByDeptIdList(queryUserDeptIdList).getData();

            if (CollUtil.isNotEmpty(userPropertyDtoList)) {


                for (String deptId : deptIdList) {

                    List<String> uIdList = new ArrayList<>();

                    List<String> matchDeptIdList = new ArrayList<>();
                    matchDeptIdList.add(deptId);

                    List<DeptDto> deptDtoList = childrenDeptMap.get(deptId);
                    if (CollUtil.isNotEmpty(deptDtoList)) {
                        List<String> collect = deptDtoList.stream().map(DeptDto::getId).collect(Collectors.toList());
                        matchDeptIdList.addAll(collect);
                    }

                    List<UserPropertyDto> dtoList = userPropertyDtoList.stream()
                            .filter(w -> matchDeptIdList.contains(w.getDeptId()))
                            .collect(Collectors.toList());

                    for (String s : matchDeptIdList) {
                        List<UserPropertyDto> uList =
                                dtoList.stream().filter(w -> CharSequenceUtil.equals(w.getDeptId(), s)).collect(Collectors.toList());

                        for (UserPropertyDto userPropertyDto : uList) {
                            String userId = userPropertyDto.getUserId();
                            if (!distinct) {
                                uIdList.add((userId));

                            } else if (!uIdList.contains((userId))) {
                                uIdList.add((userId));
                            }
                        }
                    }


                    deptUserIdMap.put(deptId, uIdList);
                }
            }
        }

        List<String> uidList = new ArrayList<>();
        for (NodeUser nodeUser : nodeUserList) {
            if (CharSequenceUtil.equals(nodeUser.getType(), NodeUserTypeEnum.USER.getValue())) {
                if (uidList.contains(nodeUser.getId()) && distinct) {
                    continue;
                }
                uidList.add(nodeUser.getId());
            }
            if (CharSequenceUtil.equals(nodeUser.getType(), NodeUserTypeEnum.DEPT.getValue())) {
                List<String> list = deptUserIdMap.get(nodeUser.getId());
                if (CollUtil.isNotEmpty(list)) {
                    for (String s : list) {
                        if (uidList.contains(s) && distinct) {
                            continue;
                        }
                        uidList.add(s);
                    }
                }
            }
        }
        return uidList;
    }


    /**
     * 构建用户
     *
     * @param nodeUserList       选项值
     * @param containDisableUser 是否包含禁用的用户
     * @param processTenantId
     * @param distinct
     * @return
     */
    default List<NodeFormatUserVo> buildBatchUser(List<NodeUser> nodeUserList, boolean containDisableUser, String processTenantId, boolean distinct) {


        List<String> userIdList = buildBatchUserIdList(nodeUserList, distinct);
        List<NodeFormatUserVo> nodeFormatUserVoList = new ArrayList<>();

        if (CollUtil.isNotEmpty(userIdList)) {
            //跨租戶的用戶id
            if (CharSequenceUtil.contains(userIdList.get(0), CROSS_ASSIGNEE_SPLIT_SYMBOL)) {
                String targetTenantId = CharSequenceUtil.split(userIdList.get(0), CROSS_ASSIGNEE_SPLIT_SYMBOL).get(0);
                String targetUserId = CharSequenceUtil.split(userIdList.get(0), CROSS_ASSIGNEE_SPLIT_SYMBOL).get(1);

                Map<String, UserDto> batchedGetUser = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(targetUserId), targetTenantId);

                UserDto userDto = batchedGetUser.get(targetUserId);
                if (!(userDto == null || (!containDisableUser && userDto.getStatus() != StatusEnum.ENABLE.getValue().intValue()))) {


                    NodeFormatUserVo nodeUserDto = NodeFormatUserVo.builder().id(userIdList.get(0)).name(userDto.getName())
                            .avatar(userDto.getAvatarUrl())
                            .tenantId(targetTenantId)
                            .build();
                    nodeFormatUserVoList.add(nodeUserDto);
                }


            } else {
                Map<String, UserDto> batchedGetUser = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(userIdList), processTenantId);

                //去重
                for (String aLong : userIdList) {
                    UserDto userDto = batchedGetUser.get(aLong);
                    if (userDto == null || (!containDisableUser && userDto.getStatus() != StatusEnum.ENABLE.getValue().intValue())) {
                        continue;
                    }
                    NodeFormatUserVo nodeUserDto = NodeFormatUserVo.builder().id(aLong).name(userDto.getName())
                            .avatar(userDto.getAvatarUrl())
                            .tenantId(CharSequenceUtil.blankToDefault(processTenantId, TenantUtil.get()))
                            .build();
                    nodeFormatUserVoList.add(nodeUserDto);
                }

            }

        }
        return nodeFormatUserVoList;

    }


    /**
     * 构建审批异常显示
     *
     * @param processInstanceId
     * @param nodeVo
     */
    default List<NodeShowVo.AssignUserExceptionRecord> buildApproveException(String mainNodeId, String mainNodeUniqueId, String nodeId, String processInstanceId, NodeShowVo nodeVo1) {

        if (CharSequenceUtil.isBlank(processInstanceId)) {
            return new ArrayList<>();
        }
        List<ProcessInstanceAssignUserExceptionRecord> tempList = ThreadLocalBizUtil.getProcessInstanceAssignUserExceptionRecordList();


        List<ProcessInstanceAssignUserExceptionRecord> processInstanceAssignUserExceptionRecordList = tempList.stream()
                .filter(w -> BizNodeUtil.getFinalNodeIdList(mainNodeId).contains(w.getMainNodeId()))
                .filter(w -> CharSequenceUtil.equals(w.getMainNodeUniqueId(), mainNodeUniqueId))
                .filter(w -> StrUtil.isBlank(nodeId) || CharSequenceUtil.equals(w.getNodeId(), nodeId))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(processInstanceAssignUserExceptionRecordList)) {
            return new ArrayList<>();
        }

        List<NodeShowVo.AssignUserExceptionRecord> assignUserExceptionRecordList = new ArrayList<>();

        for (ProcessInstanceAssignUserExceptionRecord processInstanceAssignUserExceptionRecord : processInstanceAssignUserExceptionRecordList) {

            NodeShowVo.AssignUserExceptionRecord e = new NodeShowVo.AssignUserExceptionRecord();
            e.setUserId(processInstanceAssignUserExceptionRecord.getUserId());

            UserDto userDto = ApiStrategyFactory.getStrategy().getUser(processInstanceAssignUserExceptionRecord.getUserId(), processInstanceAssignUserExceptionRecord.getTenantId());

            e.setAvatarUrl(userDto.getAvatarUrl());
            e.setName(userDto.getName());
            e.setContent(processInstanceAssignUserExceptionRecord.getContent());
            e.setBizTypeShow(IBaseEnum.getLabelByValue(processInstanceAssignUserExceptionRecord.getBizType(), ApproveAssignUserExceptionBizTypeEnum.class));

            assignUserExceptionRecordList.add(e);
        }

        return assignUserExceptionRecordList;
    }

    /**
     * 针对的是已经在执行的 或者执行完成的节点
     * 构建审批评论内容
     *
     * @param processInstanceId
     * @param mainNodeUniqueId
     * @param mainNodeId
     * @param nodeId
     * @return
     */
    default NodeFormatUserCombineVo buildApproveDesc(String processInstanceId,
                                                     String mainNodeUniqueId, String mainNodeId, String nodeId) {

        NodeFormatUserCombineVo nodeFormatUserCombineVo = new NodeFormatUserCombineVo();
        if (CharSequenceUtil.isBlank(processInstanceId)) {
            return nodeFormatUserCombineVo;
        }
        List<NodeFormatUserVo> nodeFormatUserVoList = new ArrayList<>();

        List<ProcessInstanceAssignUserRecord> templist = ThreadLocalBizUtil.getProcessInstanceAssignUserRecordList();
        assert templist != null;
        List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = templist.stream()
                .filter(w -> CharSequenceUtil.equals(w.getMainNodeUniqueId(), mainNodeUniqueId))
                .filter(w -> StrUtil.isBlank(nodeId) || CharSequenceUtil.equals(w.getNodeId(), nodeId))
                .collect(Collectors.toList());

        //处理用户评论
        if (CollUtil.isNotEmpty(processInstanceAssignUserRecordList)) {
            Set<String> taskIdList = processInstanceAssignUserRecordList.stream().map(ProcessInstanceAssignUserRecord::getTaskId).collect(Collectors.toSet());

            List<ProcessFormatNodeApproveDescVo> processFormatNodeApproveDescVos = buildUserDesc(taskIdList);
            nodeFormatUserCombineVo.setApproveDescList(processFormatNodeApproveDescVos);

        }

        List<String> userIdSet = processInstanceAssignUserRecordList.stream().map(w -> CharSequenceUtil.format("{}{}{}", w.getTenantId(),
                CROSS_ASSIGNEE_SPLIT_SYMBOL,
                w.getUserId()
        )).collect(Collectors.toList());


        if (CollUtil.isEmpty(userIdSet) && mainNodeId.equals(FlyFlowConstant.VariableKey.START_NODE)) {

            ProcessInstanceRecord processInstanceRecord = ThreadLocalBizUtil.getProcessInstanceRecord();
            String userId = processInstanceRecord.getUserId();


            NodeFormatUserVo nodeFormatUserVo = buildUser((userId), processInstanceRecord.getTenantId());
            nodeFormatUserVo.setShowTime(processInstanceRecord.getCreateTime());
            nodeFormatUserVo.setShowTimeStr(DateUtil.dateShow(processInstanceRecord.getCreateTime()));
            nodeFormatUserVo.setStatus(NodeFormatUserVoStatusEnum.YJS.getValue());
            nodeFormatUserVoList.add(nodeFormatUserVo);
        }

        List<String> uniqueList = FlowCollUtil.getUniqueList(userIdSet);

        for (String userIdWithTenantId : uniqueList) {

            List<String> split = CharSequenceUtil.split(userIdWithTenantId, CROSS_ASSIGNEE_SPLIT_SYMBOL);
            String userTenantId = split.get(0);
            String userId = split.get(1);

            List<ProcessInstanceAssignUserRecord> list =
                    processInstanceAssignUserRecordList.stream().filter(k ->
                                    CharSequenceUtil.equals(k.getUserId(), userId) &&
                                            CharSequenceUtil.equals(k.getTenantId(), userTenantId)
                            )
                            .toList();
            ProcessInstanceAssignUserRecord w = list.get(list.size() - 1);


            NodeFormatUserVo nodeFormatUserVo = buildUser((userId), userTenantId);
            if (nodeFormatUserVo == null) {
                continue;
            }
            nodeFormatUserVo.setShowTime(w.getEndTime());
            nodeFormatUserVo.setShowTimeStr(DateUtil.dateShow(w.getEndTime()));
            nodeFormatUserVo.setStatus(w.getStatus());
            nodeFormatUserVo.setOperType(w.getTaskType());
            nodeFormatUserVo.setTaskId(w.getTaskId());


            nodeFormatUserVoList.add(nodeFormatUserVo);
        }
        nodeFormatUserCombineVo.setMultiUserVoList(nodeFormatUserVoList);
        return nodeFormatUserCombineVo;
    }

    /**
     * 根据任务id渲染用户的评论
     *
     * @param taskIdList
     */
    default List<ProcessFormatNodeApproveDescVo> buildUserDesc(Set<String> taskIdList) {

        List<ProcessFormatNodeApproveDescVo> descList = new ArrayList<>();

        Map<String, List<SimpleApproveDescDto>> processInstanceApproveDesc = ThreadLocalBizUtil.getProcessInstanceApproveDesc();

        for (String taskId : taskIdList) {

            List<SimpleApproveDescDto> simpleApproveDescDtoList = processInstanceApproveDesc.get(taskId);

            if (simpleApproveDescDtoList == null) {
                simpleApproveDescDtoList = new ArrayList<>();
            }

            for (SimpleApproveDescDto simpleApproveDescDto : simpleApproveDescDtoList) {
                NodeFormatUserVo nodeFormatUserVo = buildUser(simpleApproveDescDto.getUserId(), simpleApproveDescDto.getTenantId());
                ProcessFormatNodeApproveDescVo descVo = ProcessFormatNodeApproveDescVo.builder()
                        .user(nodeFormatUserVo)
                        .desc(simpleApproveDescDto.getMessage())
                        .descType(simpleApproveDescDto.getType())
                        .sys(simpleApproveDescDto.getSys())
                        .descTypeStr(IBaseEnum.getLabelByValue(simpleApproveDescDto.getType(), OperTypeEnum.class))
                        .showTimeStr(DateUtil.dateShow(simpleApproveDescDto.getDate()))
                        .date(simpleApproveDescDto.getDate())
                        .approveImageList(simpleApproveDescDto.getApproveImageList())
                        .approveFileList(simpleApproveDescDto.getApproveFileList())
                        .signUrlList(simpleApproveDescDto.getSignUrlList())
                        .contractUrlList(simpleApproveDescDto.getContractUrlList())
                        .build();

                descList.add(descVo);
            }

        }


        CollUtil.sort(descList, (t0, t1) -> {
            long time0 = t0.getDate().getTime();
            long time1 = t1.getDate().getTime();
            return time0 > time1 ? 1 : -1;
        });

        return descList;
    }

    /**
     * 根据用户id
     *
     * @param userId
     * @param tenantId
     * @return
     */
    default NodeFormatUserVo buildUser(String userId, String tenantId) {
        if (CharSequenceUtil.isBlank(userId)) {
            return null;
        }

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, tenantId);

        if (user == null) {
            return null;
        }

        return NodeFormatUserVo.builder().id(userId).name(user.getName())
                .avatar(user.getAvatarUrl())
                .build();
    }

    /**
     * 构建审批节点额外显示
     * 包括过期时间  或签 会签等显示
     * @param processInstanceId  流程实例id
     * @param processTenantId  流程租户id
     * @param currentTaskId 当前任务id
     * @param currentMainNodeUniqueIdOfTask 当前任务的主业务节点唯一id
     * @param nodeFormatUserCombineVo  基础数据承载对象
     * @param superUserNode 对应的节点对象
     * @param mainNodeUniqueId 正在处理的节点主业务id
     * @param nodeStatus 节点的状态
     * @param nodeId 节点id
     * @param currentTaskNodeId 当前任务的节点id
     */
    default void buildApproveNodeExtraShow(String processInstanceId, String processTenantId,
                                           String currentTaskId, String currentMainNodeUniqueIdOfTask,
                                           NodeFormatUserCombineVo nodeFormatUserCombineVo, SuperUserNode superUserNode,
                                           String mainNodeUniqueId, Integer nodeStatus, String nodeId, String currentTaskNodeId) {
        //判断任务过期的时间  同一个节点 才去查询 提高效率

        if (CharSequenceUtil.isNotBlank(currentTaskId) && CharSequenceUtil.equals( currentMainNodeUniqueIdOfTask, mainNodeUniqueId) && CharSequenceUtil.equals(nodeId, currentTaskNodeId)) {
            TaskResultDto taskResultDto = CoreHttpUtil.queryTask(currentTaskId, null, processTenantId).getData();
            Date dueDate = taskResultDto.getDueDate();
            if (dueDate != null) {
                nodeFormatUserCombineVo.setTaskDueDate(cn.hutool.core.date.DateUtil.format(dueDate, "yyyy-MM-dd HH:mm"));
            }
        }
        //审批结果
        List<ProcessInstanceNodeRecord> processInstanceNodeRecordList = CollUtil.newArrayList(ThreadLocalBizUtil.getProcessInstanceNodeRecordList());
        //获取具体的当前节点


        ProcessInstanceNodeRecord processInstanceNodeRecord = processInstanceNodeRecordList.stream()
                .filter(w -> StrUtil.equals(w.getNodeId(), nodeId))
                .filter(w -> StrUtil.equals(w.getMainNodeUniqueId(), mainNodeUniqueId))
                .findFirst().orElse(null);

        if (processInstanceNodeRecord != null) {
            nodeFormatUserCombineVo.setApproveResult(processInstanceNodeRecord.getApproveResult());
            if(processInstanceNodeRecord.getApproveResult()!=null){
                nodeFormatUserCombineVo.setApproveResultShow(IBaseEnum.getLabelByValue(processInstanceNodeRecord.getApproveResult(), ApproveResultEnum.class));

            }
        }

        List<NodeFormatUserVo> nodeFormatUserVoList = nodeFormatUserCombineVo.getMultiUserVoList();
        //处理是会签 获取 还是顺签
        if (CollUtil.isNotEmpty(nodeFormatUserVoList)) {
            Integer multipleMode = superUserNode.getMultipleMode();
            nodeFormatUserCombineVo.setApproveMultipleMode(multipleMode);

            if (multipleMode == FlyFlowConstant.MULTIPLE_MODE_ONE) {
                //或签
                nodeFormatUserCombineVo.setApproveMultipleModeShow("或签");
                Boolean completeType = superUserNode.getCompleteType();

                Integer completeNum = superUserNode.getCompleteNum();

                BigDecimal completeRate = superUserNode.getCompleteRate();
                nodeFormatUserCombineVo.setApproveMultipleModeCompleteRate(completeRate);
                if (completeType) {
                    //按比例
                    if (completeRate != null && completeRate.compareTo(BigDecimal.valueOf(100)) != 0) {
                        nodeFormatUserCombineVo.setApproveMultipleModeShow(CharSequenceUtil.format("或签比例：{}%", completeRate));

                    }
                } else {
                    //按数量
                    if (completeNum != null) {
                        nodeFormatUserCombineVo.setApproveMultipleModeShow(CharSequenceUtil.format("或签数量：{}", completeNum));

                    }
                }

            } else if (multipleMode == FlyFlowConstant.MULTIPLE_MODE_ALL_SAME) {
                //会签
                nodeFormatUserCombineVo.setApproveMultipleModeShow("会签[全部通过]");

                Boolean completeType = superUserNode.getCompleteType();

                Integer completeNum = superUserNode.getCompleteNum();

                BigDecimal completeRate = superUserNode.getCompleteRate();
                nodeFormatUserCombineVo.setApproveMultipleModeCompleteRate(completeRate);
                if (completeType) {
                    //按比例
                    if (completeRate != null && completeRate.compareTo(BigDecimal.valueOf(100)) != 0) {
                        nodeFormatUserCombineVo.setApproveMultipleModeShow(CharSequenceUtil.format("会签比例：{}%", completeRate));

                    }
                } else {
                    //按数量
                    if (completeNum != null) {
                        nodeFormatUserCombineVo.setApproveMultipleModeShow(CharSequenceUtil.format("会签数量：{}", completeNum));

                    }
                }
            } else if (multipleMode == FlyFlowConstant.MULTIPLE_MODE_PART_SAME) {
                //并签
                nodeFormatUserCombineVo.setApproveMultipleModeShow("并签[全部通过]");

                Boolean completeType = superUserNode.getCompleteType();

                Integer completeNum = superUserNode.getCompleteNum();

                BigDecimal completeRate = superUserNode.getCompleteRate();
                nodeFormatUserCombineVo.setApproveMultipleModeCompleteRate(completeRate);
                if (completeType) {
                    //按比例
                    if (completeRate != null && completeRate.compareTo(BigDecimal.valueOf(100)) != 0) {
                        nodeFormatUserCombineVo.setApproveMultipleModeShow(CharSequenceUtil.format("并签比例：{}%", completeRate));
                    }
                } else {
                    //按数量
                    if (completeNum != null) {
                        nodeFormatUserCombineVo.setApproveMultipleModeShow(CharSequenceUtil.format("并签数量：{}", completeNum));
                    }
                }

            } else if (multipleMode == FlyFlowConstant.MULTIPLE_MODE_ALL_SORT) {
                //顺签
                nodeFormatUserCombineVo.setApproveMultipleModeShow("依次审批");

                //判断如果是正在处理中 渲染未执行的用户数据


                if (nodeStatus != null && nodeStatus == ProcessInstanceNodeRecordStatusEnum.JXZ.getValue().intValue()) {

                    //获取nodeUniqueId
                    //获取具体的当前节点



                    //查询变量
                    Map<String, Object> params =
                            CoreHttpUtil.queryExecutionVariablesOfProcessing(processInstanceId, processInstanceNodeRecord.getNodeUniqueId()).getData();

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

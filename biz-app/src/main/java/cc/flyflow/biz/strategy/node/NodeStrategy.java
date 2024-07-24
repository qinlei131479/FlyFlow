package cc.flyflow.biz.strategy.node;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.constants.NodeFormatUserVoStatusEnum;
import cc.flyflow.biz.entity.ProcessInstanceAssignUserRecord;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.service.IProcessInstanceAssignUserRecordService;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategyFactory;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.utils.NodeUtil;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.biz.vo.ProcessFormatNodeApproveDescVo;
import cc.flyflow.biz.vo.node.NodeFormatUserVo;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.*;
import cc.flyflow.common.dto.SignContractInfoDto;
import cc.flyflow.common.dto.SimpleApproveDescDto;
import cc.flyflow.common.dto.flow.Nobody;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.ApproveNode;
import cc.flyflow.common.dto.flow.node.ClaimNode;
import cc.flyflow.common.dto.flow.node.SignContractNode;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.dto.third.UserPropertyDto;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.common.utils.DateUtil;
import cc.flyflow.common.utils.FlowCollUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 节点策略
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

    void handleNodeShow(Map<String, Object> paramMap, String nodeId, List<NodeFormatUserVo> nodeFormatUserVoList,
                        String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList,
                        String flowId, String tenantId
    );

    /**
     * 处理用户相关节点
     *
     * @param node
     * @param nodeShowVo
     * @param selectUserNodeIdList
     * @param paramMap
     * @param processInstanceId
     * @param type
     * @param nodeFormatUserVoList
     * @param flowId
     * @param tenantId
     */
    default void handleUserNode(Node node, NodeShowVo nodeShowVo, List<String> selectUserNodeIdList, Map<String, Object> paramMap,
                                String processInstanceId, int type, List<NodeFormatUserVo> nodeFormatUserVoList,
                                String flowId, String tenantId) {

        SuperUserNode superUserNode = (SuperUserNode) node;

        Integer assignedType = superUserNode.getAssignedType();
        nodeShowVo.setSelectUser(false);
        {

            //是否需要选择用户
            boolean selectUser = selectUserNodeIdList.contains(node.getId());
            nodeShowVo.setSelectUser(selectUser);
            if (selectUser) {
                nodeShowVo.setMultiple(superUserNode.getMultiple());
            }
        }

        //数据库存储的用户任务数量
        long dbAssignUserNum = 0;
        if (StrUtil.isAllNotBlank(processInstanceId, node.getExecutionId())) {
            //抢单节点 可能没有数据
//            IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService = SpringUtil.getBean(IProcessInstanceAssignUserRecordService.class);
            List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = ThreadLocalBizUtil.getProcessInstanceAssignUserRecordList();
            dbAssignUserNum= processInstanceAssignUserRecordList.stream()
                    .filter(w-> NodeUtil.getFinalNodeIdList(node.getId()).contains(w.getNodeId()))
                    .filter(w->StrUtil.equals(w.getParentExecutionId(),node.getExecutionId()))
                    .count();
//            dbAssignUserNum = processNodeRecordAssignUserService
//                    .lambdaQuery()
//                    .in(ProcessInstanceAssignUserRecord::getNodeId, NodeUtil.getFinalNodeIdList(node.getId()))
//                    .eq(ProcessInstanceAssignUserRecord::getParentExecutionId, node.getExecutionId())
//                    .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceId)
//                    .orderByAsc(ProcessInstanceAssignUserRecord::getCreateTime)
//                    .count();
        }

        // 用户列表
        if (StrUtil.isAllNotBlank(processInstanceId, node.getExecutionId()) &&
                (type == NodeTypeEnum.CLAIM.getValue()) && dbAssignUserNum > 0) {
            buildApproveDesc(node, processInstanceId, nodeShowVo, nodeFormatUserVoList);
        } else if (StrUtil.isAllNotBlank(processInstanceId, node.getExecutionId()) &&
                (type != NodeTypeEnum.CLAIM.getValue())) {

            if (type == NodeTypeEnum.APPROVAL.getValue()) {
                buildApproveDesc(node, processInstanceId, nodeShowVo, nodeFormatUserVoList);
            }
            if (type == NodeTypeEnum.SIGN_CONTRACT.getValue()) {
                buildApproveDesc(node, processInstanceId, nodeShowVo, nodeFormatUserVoList);
                buildSignContract(node, processInstanceId, nodeShowVo, nodeFormatUserVoList);
            }

        } else {
            ApprovalNodeAssignedTypeStrategy strategy = ApprovalNodeAssignedTypeStrategyFactory.getStrategy(assignedType);
            if (strategy != null) {
                List<NodeUser> nodeUserList = strategy.handle(node, processInstanceId, paramMap, flowId, tenantId);

                if (CollUtil.isEmpty(nodeUserList)) {
                    //没有处理人
                    //走审批人为空策略
                    Nobody nobody = null;
                    if (type == NodeTypeEnum.APPROVAL.getValue().intValue()) {
                        ApproveNode approveNode = (ApproveNode) node;
                        nobody = approveNode.getNobody();
                    }
                    if (type == NodeTypeEnum.SIGN_CONTRACT.getValue().intValue()) {
                        SignContractNode signContractNode = (SignContractNode) node;
                        nobody = signContractNode.getNobody();
                    }
                    if (type == NodeTypeEnum.CLAIM.getValue().intValue()) {
                        ClaimNode claimNode = (ClaimNode) node;
                        nobody = claimNode.getNobody();
                    }


                    if (nobody != null) {
                        String handler = nobody.getHandler();

                        if (StrUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_ADMIN)) {
                            //指派给管理员
                            IRemoteService remoteService = SpringUtil.getBean(IRemoteService.class);
                            String adminId = remoteService.queryProcessAdmin(flowId).getData();

                            NodeUser nodeUser =
                                    NodeUser.builder().id(adminId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                            nodeUserList.add(nodeUser);
                        }

                        if (StrUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_USER)) {
                            //指定用户

                            NodeUser nodeUser = nobody.getAssignedUser().get(0);


                            nodeUserList.add(nodeUser);

                        }
                    }


                }
                List<NodeFormatUserVo> nodeFormatUserVos = buildBatchUser(nodeUserList,
                        false);
                nodeFormatUserVoList.addAll(nodeFormatUserVos);
            }
        }

    }

    /**
     * 批量构建用户id
     *
     * @param nodeUserList
     * @return
     */
    default List<String> buildBatchUserIdList(List<NodeUser> nodeUserList) {

        if (CollUtil.isEmpty(nodeUserList)) {
            return new ArrayList<>();
        }

        //部门id
        List<String> deptIdList = nodeUserList.stream().filter(w -> StrUtil.equals(w.getType(),
                NodeUserTypeEnum.DEPT.getValue())).map(NodeUser::getId).collect(Collectors.toList());

        IRemoteService iRemoteService = SpringUtil.getBean(IRemoteService.class);


        //每个部门下的用户id集合
        Map<String, List<String>> deptUserIdMap = new HashMap<>();

        if (CollUtil.isNotEmpty(deptIdList)) {

            Set<String> deptIdSet = new LinkedHashSet<>(deptIdList);

            //要查询下级的部门
            List<String> queryChildrenDeptIdList = new ArrayList<>();

            for (NodeUser nodeUser : nodeUserList) {
                //找出来包含子级的
                if (StrUtil.equals(nodeUser.getType(), NodeUserTypeEnum.DEPT.getValue()) && nodeUser.getContainChildrenDept()) {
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
                                dtoList.stream().filter(w -> StrUtil.equals(w.getDeptId(), s)).collect(Collectors.toList());

                        for (UserPropertyDto userPropertyDto : uList) {
                            String userId = userPropertyDto.getUserId();
                            if (!uIdList.contains((userId))) {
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
            if (StrUtil.equals(nodeUser.getType(), NodeUserTypeEnum.USER.getValue())) {
                if (uidList.contains(nodeUser.getId())) {
                    continue;
                }
                uidList.add(nodeUser.getId());
            }
            if (StrUtil.equals(nodeUser.getType(), NodeUserTypeEnum.DEPT.getValue())) {
                List<String> list = deptUserIdMap.get(nodeUser.getId());
                if (CollUtil.isNotEmpty(list)) {
                    for (String s : list) {
                        if (uidList.contains(s)) {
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
     * @return
     */
    default List<NodeFormatUserVo> buildBatchUser(List<NodeUser> nodeUserList, boolean containDisableUser) {

        List<String> userIdList = buildBatchUserIdList(nodeUserList);
        List<NodeFormatUserVo> nodeFormatUserVoList = new ArrayList<>();

        if (CollUtil.isNotEmpty(userIdList)) {
            Map<String, UserDto> batchedGetUser = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(userIdList));
            for (String aLong : userIdList) {
                UserDto userDto = batchedGetUser.get(aLong);
                if (userDto == null || (!containDisableUser && userDto.getStatus() != StatusEnum.ENABLE.getValue().intValue())) {
                    continue;
                }
                NodeFormatUserVo nodeUserDto = NodeFormatUserVo.builder().id(aLong).name(userDto.getName())
                        .avatar(userDto.getAvatarUrl())
                        .build();
                nodeFormatUserVoList.add(nodeUserDto);
            }
        }
        return nodeFormatUserVoList;
    }

    /**
     * 构建签署合同节点
     *
     * @param node
     * @param processInstanceId
     * @param nodeShowVo
     * @param nodeFormatUserVoList
     * @return
     */
    default void buildSignContract(Node node, String processInstanceId, NodeShowVo nodeShowVo,
                                   List<NodeFormatUserVo> nodeFormatUserVoList) {


        IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService = SpringUtil.getBean(IProcessInstanceAssignUserRecordService.class);
        List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = processNodeRecordAssignUserService
                .lambdaQuery()
                .in(ProcessInstanceAssignUserRecord::getNodeId, NodeUtil.getFinalNodeIdList(node.getId()))
                .in(ProcessInstanceAssignUserRecord::getParentExecutionId, node.getExecutionId())
                .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceId)
                .orderByAsc(ProcessInstanceAssignUserRecord::getCreateTime)
                .list();

        //处理用户评论
        if (CollUtil.isNotEmpty(processInstanceAssignUserRecordList)) {
            List<String> taskIdList =
                    processInstanceAssignUserRecordList.stream().map(ProcessInstanceAssignUserRecord::getTaskId).collect(Collectors.toList());

            Map<String, SignContractInfoDto> taskUrlMap = new HashMap<>();

            if (CollUtil.isNotEmpty(taskIdList)) {
                Map<String, SignContractInfoDto> data = CoreHttpUtil.queryTaskSignContractInfo(taskIdList).getData();
                taskUrlMap.putAll(data);
            }
            for (ProcessInstanceAssignUserRecord processInstanceAssignUserRecord : processInstanceAssignUserRecordList) {
                String taskId = processInstanceAssignUserRecord.getTaskId();

                SignContractInfoDto signContractInfoDto = taskUrlMap.get(taskId);
                if (signContractInfoDto != null) {
                    NodeFormatUserVo nodeFormatUserVo = nodeFormatUserVoList.stream().filter(w -> StrUtil.equals(w.getId(),
                            processInstanceAssignUserRecord.getUserId())).findAny().orElse(null);
                    if (nodeFormatUserVo != null) {
                        nodeFormatUserVo.setSignUrl(signContractInfoDto.getUrl());
                        nodeFormatUserVo.setShowTimeStr(DateUtil.dateShow(signContractInfoDto.getFinishTime()));
                        if (nodeFormatUserVo.getStatus() != null && nodeFormatUserVo.getStatus().intValue() == NodeFormatUserVoStatusEnum.YJS.getValue()) {
                            if (signContractInfoDto.getResult() != null) {
                                nodeFormatUserVo.setSignContractResult(signContractInfoDto.getResult());
                            }


                        }
                    }
                }


            }

        }


    }

    /**
     * 构建审批评论内容
     *
     * @param node
     * @param processInstanceId
     * @param nodeVo
     * @param nodeFormatUserVoList
     * @return
     */
    default void buildApproveDesc(Node node, String processInstanceId, NodeShowVo nodeVo,
                                  List<NodeFormatUserVo> nodeFormatUserVoList) {

        if (StrUtil.isBlank(processInstanceId)) {
            return;
        }


//        IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService = SpringUtil.getBean(IProcessInstanceAssignUserRecordService.class);
//        List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = processNodeRecordAssignUserService
//                .lambdaQuery()
//                .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceId)
//                .in(ProcessInstanceAssignUserRecord::getNodeId, NodeUtil.getFinalNodeIdList(node.getId()))
//                .eq(ProcessInstanceAssignUserRecord::getParentExecutionId, node.getExecutionId())
//                .orderByAsc(ProcessInstanceAssignUserRecord::getCreateTime)
//                .list();

        List<ProcessInstanceAssignUserRecord> templist = ThreadLocalBizUtil.getProcessInstanceAssignUserRecordList();
        List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = templist.stream()
                .filter(w -> NodeUtil.getFinalNodeIdList(node.getId()).contains(w.getNodeId()))
                .filter(w -> StrUtil.equals(w.getParentExecutionId(), node.getExecutionId())).collect(Collectors.toList());

        //处理用户评论
        if (CollUtil.isNotEmpty(processInstanceAssignUserRecordList)) {
            Set<String> taskIdList = processInstanceAssignUserRecordList.stream().map(ProcessInstanceAssignUserRecord::getTaskId).collect(Collectors.toSet());

            List<ProcessFormatNodeApproveDescVo> descList = new ArrayList<>();

            Map<String, List<SimpleApproveDescDto>> processInstanceApproveDesc = ThreadLocalBizUtil.getProcessInstanceApproveDesc();

            for (String taskId : taskIdList) {

                List<SimpleApproveDescDto> simpleApproveDescDtoList = processInstanceApproveDesc.get(taskId);

//                List<SimpleApproveDescDto> simpleApproveDescDtoList = CoreHttpUtil.queryTaskComments(taskId).getData();
                if (simpleApproveDescDtoList == null) {
                    simpleApproveDescDtoList = new ArrayList<>();
                }

                for (SimpleApproveDescDto simpleApproveDescDto : simpleApproveDescDtoList) {
                    NodeFormatUserVo nodeFormatUserVo = buildUser(simpleApproveDescDto.getUserId());
                    ProcessFormatNodeApproveDescVo descVo = ProcessFormatNodeApproveDescVo.builder()
                            .user(nodeFormatUserVo)
                            .desc(simpleApproveDescDto.getMessage())
                            .descType(simpleApproveDescDto.getType())
                            .sys(simpleApproveDescDto.getSys())
                            .descTypeStr(IBaseEnum.getLabelByValue(simpleApproveDescDto.getType(), ApproveDescTypeEnum.class))
                            .showTimeStr(DateUtil.dateShow(simpleApproveDescDto.getDate()))
                            .date(simpleApproveDescDto.getDate())
                            .approveImageList(simpleApproveDescDto.getApproveImageList())
                            .approveFileList(simpleApproveDescDto.getApproveFileList())
                            .signUrlList(simpleApproveDescDto.getSignUrlList())
                            .build();

                    descList.add(descVo);
                }

            }


            CollUtil.sort(descList, new Comparator<ProcessFormatNodeApproveDescVo>() {
                @Override
                public int compare(ProcessFormatNodeApproveDescVo t0,
                                   ProcessFormatNodeApproveDescVo t1) {
                    long time0 = t0.getDate().getTime();
                    long time1 = t1.getDate().getTime();
                    return time0 > time1 ? 1 : -1;
                }
            });

            nodeVo.setApproveDescList(descList);

        }

        List<String> userIdSet = processInstanceAssignUserRecordList.stream().map(ProcessInstanceAssignUserRecord::getUserId).collect(Collectors.toList());


        if (CollUtil.isEmpty(userIdSet) && node.getId().equals(FlyFlowConstant.VariableKey.START_NODE)) {

//            IProcessInstanceRecordService processInstanceRecordService = SpringUtil.getBean(IProcessInstanceRecordService.class);
//            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery().eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId).one();
            ProcessInstanceRecord processInstanceRecord = ThreadLocalBizUtil.getProcessInstanceRecord();
            String userId = processInstanceRecord.getUserId();


            NodeFormatUserVo nodeFormatUserVo = buildUser((userId));
            nodeFormatUserVo.setShowTime(processInstanceRecord.getCreateTime());
            nodeFormatUserVo.setShowTimeStr(DateUtil.dateShow(processInstanceRecord.getCreateTime()));
            nodeFormatUserVo.setStatus(NodeFormatUserVoStatusEnum.YJS.getValue());
//            userVo.setOperType(w.getTaskType());

            nodeFormatUserVoList.add(nodeFormatUserVo);
        }

        List<String> uniqueList = FlowCollUtil.getUniqueList(userIdSet);

        for (String userId : uniqueList) {

            List<ProcessInstanceAssignUserRecord> list =
                    processInstanceAssignUserRecordList.stream().filter(k -> StrUtil.equals(k.getUserId(), userId))
                            .collect(Collectors.toList());
            ProcessInstanceAssignUserRecord w = list.get(list.size() - 1);


            NodeFormatUserVo nodeFormatUserVo = buildUser((userId));
            if (nodeFormatUserVo == null) {
                continue;
            }
            nodeFormatUserVo.setShowTime(w.getEndTime());
            nodeFormatUserVo.setShowTimeStr(DateUtil.dateShow(w.getEndTime()));
            nodeFormatUserVo.setStatus(w.getStatus());
            nodeFormatUserVo.setOperType(w.getTaskType());


            nodeFormatUserVoList.add(nodeFormatUserVo);
        }
    }

    /**
     * 根据用户id
     *
     * @param userId
     * @return
     */
    default NodeFormatUserVo buildUser(String userId) {
        if (StrUtil.isBlank(userId)) {
            return null;
        }

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);

        if (user == null) {
            return null;
        }

        NodeFormatUserVo nodeUserDto = NodeFormatUserVo.builder().id(userId).name(user.getName())
                .avatar(user.getAvatarUrl())
                .build();
        return nodeUserDto;
    }
}

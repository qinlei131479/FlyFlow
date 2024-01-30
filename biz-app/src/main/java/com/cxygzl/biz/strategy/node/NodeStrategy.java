package com.cxygzl.biz.strategy.node;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.cxygzl.biz.api.ApiStrategyFactory;
import com.cxygzl.biz.constants.NodeFormatUserVoStatusEnum;
import com.cxygzl.biz.entity.ProcessInstanceAssignUserRecord;
import com.cxygzl.biz.entity.ProcessInstanceExecution;
import com.cxygzl.biz.entity.ProcessInstanceRecord;
import com.cxygzl.biz.service.IProcessInstanceAssignUserRecordService;
import com.cxygzl.biz.service.IProcessInstanceExecutionService;
import com.cxygzl.biz.service.IProcessInstanceRecordService;
import com.cxygzl.biz.service.IRemoteService;
import com.cxygzl.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import com.cxygzl.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategyFactory;
import com.cxygzl.biz.utils.CoreHttpUtil;
import com.cxygzl.biz.vo.ProcessFormatNodeApproveDescVo;
import com.cxygzl.biz.vo.node.NodeFormatUserVo;
import com.cxygzl.biz.vo.node.NodeShowVo;
import com.cxygzl.common.constants.ApproveDescTypeEnum;
import com.cxygzl.common.constants.NodeTypeEnum;
import com.cxygzl.common.constants.NodeUserTypeEnum;
import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.dto.SignContractInfoDto;
import com.cxygzl.common.dto.SimpleApproveDescDto;
import com.cxygzl.common.dto.flow.Node;
import com.cxygzl.common.dto.flow.NodeUser;
import com.cxygzl.common.dto.third.UserDto;

import java.util.*;
import java.util.stream.Collectors;

import static com.cxygzl.common.constants.ProcessInstanceConstant.DEFAULT_EMPTY_ASSIGN;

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
                        String processInstanceId, Node node, NodeShowVo nodeVo, List<String> selectUserNodeIdList);

    /**
     * 处理用户相关节点
     * @param node
     * @param nodeShowVo
     * @param selectUserNodeIdList
     * @param paramMap
     * @param processInstanceId
     * @param type
     * @param nodeFormatUserVoList
     */
    default void handleUserNode(Node node,NodeShowVo nodeShowVo, List<String> selectUserNodeIdList, Map<String, Object> paramMap,
                                String processInstanceId,int type,List<NodeFormatUserVo> nodeFormatUserVoList){

        Integer assignedType = node.getAssignedType();
        nodeShowVo.setSelectUser(false);
        {

            //是否需要选择用户
            boolean selectUser = selectUserNodeIdList.contains(node.getId());
            nodeShowVo.setSelectUser(selectUser);
            if (selectUser) {
                nodeShowVo.setMultiple(node.getMultiple());
            }
        }


        // 用户列表
        if (StrUtil.isAllNotBlank(processInstanceId, node.getExecutionId()) && type != NodeTypeEnum.CC.getValue().intValue()) {

            if (type == NodeTypeEnum.APPROVAL.getValue().intValue()) {
                buildApproveDesc(node, processInstanceId, nodeShowVo, nodeFormatUserVoList);

            }
            if (type == NodeTypeEnum.SIGN_CONTRACT.getValue().intValue()) {
                buildApproveDesc(node, processInstanceId, nodeShowVo, nodeFormatUserVoList);
                buildSignContract(node, processInstanceId, nodeShowVo, nodeFormatUserVoList);

            }

        } else   {
            ApprovalNodeAssignedTypeStrategy strategy = ApprovalNodeAssignedTypeStrategyFactory.getStrategy(assignedType);
            if(strategy!=null){
                strategy.handle(node,processInstanceId,nodeShowVo,nodeFormatUserVoList,paramMap);
            }
        }

    }

    default    List<NodeFormatUserVo> buildUser(List<NodeUser> nodeUserList) {
        List<NodeFormatUserVo> nodeFormatUserVoList = new ArrayList<>();
        //用户id
        List<String> userIdList = nodeUserList.stream().filter(w -> StrUtil.equals(w.getType(),
                NodeUserTypeEnum.USER.getKey())).map(w -> (w.getId())).collect(Collectors.toList());
        //部门id
        List<String> deptIdList = nodeUserList.stream().filter(w -> StrUtil.equals(w.getType(), NodeUserTypeEnum.DEPT.getKey())).map(w -> (w.getId())).collect(Collectors.toList());

        if (CollUtil.isNotEmpty(deptIdList)) {

            IRemoteService iRemoteService = SpringUtil.getBean(IRemoteService.class);

            List<String> data =
                    iRemoteService.queryUserIdListByDepIdList(deptIdList.stream().map(w -> String.valueOf(w)).collect(Collectors.toList())).getData();

            if (CollUtil.isNotEmpty(data)) {
                for (String datum : data) {
                    if (!userIdList.contains((datum))) {
                        userIdList.add((datum));
                    }
                }
            }
        }
        {
            for (String aLong : userIdList) {
                nodeFormatUserVoList.addAll(CollUtil.newArrayList(buildUser(aLong)));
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
    default     void buildSignContract(Node node, String processInstanceId, NodeShowVo nodeShowVo,
                                          List<NodeFormatUserVo> nodeFormatUserVoList) {
        IProcessInstanceExecutionService processExecutionService = SpringUtil.getBean(IProcessInstanceExecutionService.class);
        List<ProcessInstanceExecution> processExecutionList = processExecutionService.lambdaQuery()
                .eq(ProcessInstanceExecution::getExecutionId, node.getExecutionId())
                .list();
        List<String> childExecutionIdList = processExecutionList.stream().map(w -> w.getChildExecutionId()).collect(Collectors.toList());

        if (CollUtil.isEmpty(processExecutionList)) {
            childExecutionIdList.add(node.getExecutionId());
        }

        IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService = SpringUtil.getBean(IProcessInstanceAssignUserRecordService.class);
        List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = processNodeRecordAssignUserService
                .lambdaQuery()
                .ne(ProcessInstanceAssignUserRecord::getUserId, DEFAULT_EMPTY_ASSIGN)
                .eq(!StrUtil.startWith(node.getId(), ProcessInstanceConstant.VariableKey.STARTER), ProcessInstanceAssignUserRecord::getNodeId, node.getId())
                .like(StrUtil.startWith(node.getId(), ProcessInstanceConstant.VariableKey.STARTER),
                        ProcessInstanceAssignUserRecord::getNodeId, ProcessInstanceConstant.VariableKey.STARTER)
                .in(ProcessInstanceAssignUserRecord::getExecutionId, childExecutionIdList)
                .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceId)
                .orderByAsc(ProcessInstanceAssignUserRecord::getCreateTime)
                .list();

        //处理用户评论
        if (CollUtil.isNotEmpty(processInstanceAssignUserRecordList)) {
            List<String> taskIdList =
                    processInstanceAssignUserRecordList.stream().map(w -> w.getTaskId()).collect(Collectors.toList());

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
                        nodeFormatUserVo.setShowTimeStr(com.cxygzl.common.utils.DateUtil.dateShow(signContractInfoDto.getFinishTime()));
                        if (nodeFormatUserVo.getStatus() != null && nodeFormatUserVo.getStatus().intValue() == NodeFormatUserVoStatusEnum.YJS.getCode()) {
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
    default   void buildApproveDesc(Node node, String processInstanceId, NodeShowVo nodeVo,
                                         List<NodeFormatUserVo> nodeFormatUserVoList) {
        IProcessInstanceExecutionService processExecutionService = SpringUtil.getBean(IProcessInstanceExecutionService.class);
        List<ProcessInstanceExecution> processExecutionList = processExecutionService.lambdaQuery()
                .eq(ProcessInstanceExecution::getExecutionId, node.getExecutionId())
                .list();
        List<String> childExecutionIdList = processExecutionList.stream().map(w -> w.getChildExecutionId()).collect(Collectors.toList());

        if (CollUtil.isEmpty(processExecutionList)) {
            childExecutionIdList.add(node.getExecutionId());
        }

        IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService = SpringUtil.getBean(IProcessInstanceAssignUserRecordService.class);
        List<ProcessInstanceAssignUserRecord> processInstanceAssignUserRecordList = processNodeRecordAssignUserService
                .lambdaQuery()
                .ne(ProcessInstanceAssignUserRecord::getUserId, DEFAULT_EMPTY_ASSIGN)
                .eq(!StrUtil.startWith(node.getId(), ProcessInstanceConstant.VariableKey.STARTER), ProcessInstanceAssignUserRecord::getNodeId, node.getId())
                .like(StrUtil.startWith(node.getId(), ProcessInstanceConstant.VariableKey.STARTER),
                        ProcessInstanceAssignUserRecord::getNodeId, ProcessInstanceConstant.VariableKey.STARTER)
                .in(ProcessInstanceAssignUserRecord::getExecutionId, childExecutionIdList)
                .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceId)
                .orderByAsc(ProcessInstanceAssignUserRecord::getCreateTime)
                .list();

        //处理用户评论
        if (CollUtil.isNotEmpty(processInstanceAssignUserRecordList)) {
            Set<String> taskIdList = processInstanceAssignUserRecordList.stream().map(w -> w.getTaskId()).collect(Collectors.toSet());

            List<ProcessFormatNodeApproveDescVo> descList = new ArrayList();

            for (String taskId : taskIdList) {
                List<SimpleApproveDescDto> simpleApproveDescDtoList = CoreHttpUtil.queryTaskComments(taskId).getData();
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
                            .descTypeStr(ApproveDescTypeEnum.get(simpleApproveDescDto.getType()).getName())
                            .showTimeStr(com.cxygzl.common.utils.DateUtil.dateShow(simpleApproveDescDto.getDate()))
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


        Set<String> userIdSet = processInstanceAssignUserRecordList.stream().map(w -> w.getUserId()).collect(Collectors.toSet());
        if (CollUtil.isEmpty(userIdSet) && node.getId().equals(ProcessInstanceConstant.VariableKey.STARTER)) {

            IProcessInstanceRecordService processInstanceRecordService = SpringUtil.getBean(IProcessInstanceRecordService.class);
            ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.lambdaQuery().eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId).one();
            String userId = processInstanceRecord.getUserId();


            NodeFormatUserVo nodeFormatUserVo = buildUser((userId));
            nodeFormatUserVo.setShowTime(processInstanceRecord.getCreateTime());
            nodeFormatUserVo.setShowTimeStr(com.cxygzl.common.utils.DateUtil.dateShow(processInstanceRecord.getCreateTime()));
            nodeFormatUserVo.setStatus(NodeFormatUserVoStatusEnum.YJS.getCode());
//            userVo.setOperType(w.getTaskType());

            nodeFormatUserVoList.add(nodeFormatUserVo);
        }

        for (String userId : userIdSet) {

            List<ProcessInstanceAssignUserRecord> list =
                    processInstanceAssignUserRecordList.stream().filter(k -> StrUtil.equals(k.getUserId(), userId))
                            .collect(Collectors.toList());
            ProcessInstanceAssignUserRecord w = list.get(list.size() - 1);


            NodeFormatUserVo nodeFormatUserVo = buildUser((userId));
            if (nodeFormatUserVo == null) {
                continue;
            }
            nodeFormatUserVo.setShowTime(w.getEndTime());
            nodeFormatUserVo.setShowTimeStr(com.cxygzl.common.utils.DateUtil.dateShow(w.getEndTime()));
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
    default  NodeFormatUserVo buildUser(String userId) {
        if (StrUtil.isBlank(userId)) {
            return null;
        }

        UserDto user = ApiStrategyFactory.getStrategy().getUser(userId);

        if (user == null) {
            return null;
        }

        NodeFormatUserVo nodeUserDto = NodeFormatUserVo.builder().id(userId).name(user.getName())
                .avatar(user.getAvatarUrl())
                .build();
        return nodeUserDto;
    }
}

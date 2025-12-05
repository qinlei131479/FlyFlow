package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.constants.ProcessInstanceNodeRecordStatusEnum;
import cc.flyflow.biz.constants.ProcessInstanceRecordStatusEnum;
import cc.flyflow.biz.entity.ProcessInstanceAssignUserRecord;
import cc.flyflow.biz.entity.ProcessInstanceNodeRecord;
import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.service.*;
import cc.flyflow.biz.utils.BizNodeUtil;
import cc.flyflow.biz.utils.CoreHttpUtil;
import cc.flyflow.biz.vo.NextNodeQueryVO;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.constants.OperTypeEnum;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TaskServiceImpl implements ITaskService {

    @Resource
    private IProcessInstanceNodeRecordService processInstanceNodeRecordService;
    @Resource
    private IParamDataService paramDataService;
    @Resource
    private IProcessInstanceAssignUserRecordService processNodeRecordAssignUserService;
    @Resource
    private IProcessInstanceRecordService processInstanceRecordService;
    @Resource
    private IProcessInstanceAssignUserRecordService processInstanceAssignUserRecordService;
    @Resource
    private IProcessInstanceOperRecordService processInstanceOperRecordService;

    @Resource
    private AbstractTaskBaseService handleTaskServiceImpl;
    @Resource
    private AbstractTaskBaseService claimTaskServiceImpl;
    @Resource
    private AbstractTaskBaseService voteTaskServiceImpl;

    @Resource
    private AbstractTaskBaseService approveTaskServiceImpl;


    /**
     * 完成任务
     * 加锁是为了防止同时提交任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> completeTask(TaskParamDto taskParamDto) {
        taskParamDto.setApproveResult(true);

        return approveTaskServiceImpl.completeTask(taskParamDto);


    }


    /**
     * 拒绝任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> refuseTask(TaskParamDto taskParamDto) {

        String userId = UserUtil.getCurrentUserId();
        taskParamDto.setUserId(String.valueOf(userId));
        taskParamDto.setApproveResult(false);
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, null);
        taskParamDto.setUserName(userDto.getName());

        R<String> processTenantIdR = paramDataService.getParamValue(FlyFlowConstant.VariableKey.TASK_PROCESS_TENANT_ID, taskParamDto.getTaskId(), null);

        //判断任务是否存在
        R<TaskResultDto> re = CoreHttpUtil.queryTask(taskParamDto.getTaskId(), userId, processTenantIdR.getData());
        if (!re.isOk()) {
            return R.fail(re.getMsg());
        }
        TaskResultDto taskResultDto = re.getData();


        String mainNodeId = taskResultDto.getMainNodeId();
        String flowId = taskResultDto.getFlowId();
        Node node = paramDataService.getNode(flowId, mainNodeId).getData();
        assert node != null;

        Integer type = node.getType();
        if (type != NodeTypeEnum.APPROVAL.getValue().intValue()  && type != NodeTypeEnum.GROUP_APPROVAL.getValue().intValue()) {
            return R.fail("非审批节点，禁止提交");
        }



        R<Object> r = CoreHttpUtil.completeTask(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.REFUSE.getValue(), "审批拒绝",
                processTenantIdR.getData());


        return R.success();
    }


    /**
     * 办理任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> completeHandleTask(TaskParamDto taskParamDto) {
        return handleTaskServiceImpl.completeTask(taskParamDto);
    }

    /**
     * 完成抢单任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> completeClaimTask(TaskParamDto taskParamDto) {
        return claimTaskServiceImpl.completeTask(taskParamDto);

    }

    /**
     * 完成投票任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> completeVoteTask(TaskParamDto taskParamDto) {
        return voteTaskServiceImpl.completeTask(taskParamDto);
    }

    /**
     * 放弃投票任务--弃权
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> abstainVoteTask(TaskParamDto taskParamDto) {

        String userId = UserUtil.getCurrentUserId();
        taskParamDto.setUserId(String.valueOf(userId));
        taskParamDto.setApproveResult(false);
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(userId, null);
        taskParamDto.setUserName(userDto.getName());

        //判断任务是否存在
        R<TaskResultDto> re = CoreHttpUtil.queryTask(taskParamDto.getTaskId(), userId, null);
        if (!re.isOk()) {
            return R.fail(re.getMsg());
        }
        TaskResultDto taskResultDto = re.getData();


        String mainNodeId = taskResultDto.getMainNodeId();
        String flowId = taskResultDto.getFlowId();
        Node node = paramDataService.getNode(flowId, mainNodeId).getData();
        assert node != null;

        Integer type = node.getType();
        if (type != NodeTypeEnum.VOTE.getValue().intValue()) {
            return R.fail("非投票节点，禁止提交");
        }



        R<Object> r = CoreHttpUtil.abstainVoteTask(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.ABSTAIN_VOTE.getValue(),
                "弃权", null);


        return R.success();
    }

    /**
     * 抢单
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> claimTask(TaskParamDto taskParamDto) {
        String userId = UserUtil.getCurrentUserId();
        taskParamDto.setUserId(userId);

        String taskId = taskParamDto.getTaskId();
        TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskId, null, null).getData();
        taskParamDto.setProcessInstanceId(taskResultDto.getProcessInstanceId());


        R<Object> r = CoreHttpUtil.claimTask(taskParamDto);
        if (r.isOk()) {
            processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.CLAIM.getValue(), "抢单成功", null);

        }
        return r;
    }

    /**
     * 退单
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> unclaimTask(TaskParamDto taskParamDto) {
        String userId = UserUtil.getCurrentUserId();
        taskParamDto.setUserId(userId);


        R<Object> r = CoreHttpUtil.unclaimTask(taskParamDto);
        if (r.isOk()) {
            processInstanceOperRecordService.saveRecord(userId, taskParamDto, OperTypeEnum.UN_CLAIM.getValue(), "退单成功", null);
        }
        return r;
    }


    /**
     * 前加签
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> delegateTask(TaskParamDto taskParamDto) {


        taskParamDto.setUserId(UserUtil.getCurrentUserId());
        UserDto user = ApiStrategyFactory.getStrategy().getUser(taskParamDto.getTargetUserId(), TenantUtil.get());
        taskParamDto.setTargetUserName(user.getName());

        R<Object> r = CoreHttpUtil.delegateTask(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        //成功了 处理节点
        String processInstanceId = taskParamDto.getProcessInstanceId();
        ProcessInstanceRecord byProcessInstanceId = processInstanceRecordService.getByProcessInstanceIdWithoutLargeData(processInstanceId, null);

        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
                OperTypeEnum.FRONT_JOIN.getValue(), "委派任务", byProcessInstanceId.getTenantId());


        return R.success();
    }

    /**
     * 加签完成任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> resolveTask(TaskParamDto taskParamDto) {
        taskParamDto.setUserId(UserUtil.getCurrentUserId());
        R<Object> r = CoreHttpUtil.resolveTask(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
                OperTypeEnum.RESOLVE.getValue(), "完成任务", null);


        return R.success();
    }

    /**
     * 设置执行人
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> setAssignee(TaskParamDto taskParamDto) {
        taskParamDto.setUserId(UserUtil.getCurrentUserId());
        UserDto user = ApiStrategyFactory.getStrategy().getUser(taskParamDto.getTargetUserId(), null);
        taskParamDto.setTargetUserName(user.getName());
        R<Object> r = CoreHttpUtil.setAssignee(taskParamDto);
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
                OperTypeEnum.BACK_JOIN.getValue(), "转办任务", null);
        return R.success();
    }

    /**
     * 添加执行人
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> addAssignee(TaskParamDto taskParamDto) {
        taskParamDto.setUserId(UserUtil.getCurrentUserId());

        List<String> targetUserIdList = taskParamDto.getTargetUserIdList();
        //判断当前用户是否已经存在了
        String taskId = taskParamDto.getTaskId();


        ProcessInstanceAssignUserRecord processInstanceAssignUserRecord = processNodeRecordAssignUserService
                .getOne(QueryWrapper.create().eq(ProcessInstanceAssignUserRecord::getTaskId, taskId)
                        .eq(ProcessInstanceAssignUserRecord::getUserId, UserUtil.getCurrentUserId())
                        .orderBy(ProcessInstanceAssignUserRecord::getCreateTime, false));
        //查询未执行的人员--待办人员
        R<List<TaskDto>> listR = CoreHttpUtil.queryTaskAssignee(processInstanceAssignUserRecord.getNodeId(),
                processInstanceAssignUserRecord.getProcessInstanceId(),
                false, processInstanceAssignUserRecord.getNodeUniqueId(), null);
        if (!listR.isOk()) {
            return R.fail(listR.getMsg());
        }
        List<TaskDto> taskDtoList = listR.getData();
        //过滤一下要减签的
        List<TaskDto> collect =
                taskDtoList.stream().filter(w -> targetUserIdList.contains(w.getAssign())).collect(Collectors.toList());


        if (CollUtil.isNotEmpty(collect)) {
            Set<String> uidSet = collect.stream().map(TaskDto::getAssign).collect(Collectors.toSet());

            List<String> userNameList = new ArrayList<>();


            Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(uidSet, null);

            for (String s : uidSet) {
                UserDto user = userDtoMap.get(s);
                userNameList.add(user.getName());
            }
            return R.fail(CharSequenceUtil.format("{}，已经是该任务执行人，不能被加签", CollUtil.join(userNameList, ",")));
        }


        List<String> targetUserNameList = new ArrayList<>();

        Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(targetUserIdList), null);

        for (String s : targetUserIdList) {
            UserDto user = userDtoMap.get(s);
            targetUserNameList.add(user.getName());
        }
        taskParamDto.setTargetUserNameList(targetUserNameList);

        R<Object> r = CoreHttpUtil.addAssignee(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
                OperTypeEnum.ADD_ASSIGNEE.getValue(), "添加审批人", null);
        return R.success();
    }

    /**
     * 减少执行人
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> delAssignee(TaskParamDto taskParamDto) {
        taskParamDto.setUserId(UserUtil.getCurrentUserId());

        List<String> targetUserIdList = taskParamDto.getTargetUserIdList();
        if (targetUserIdList.contains(UserUtil.getCurrentUserId())) {
            return R.fail("不能删除当前用户");
        }
        //判断当前用户是否已经存在了
        String taskId = taskParamDto.getTaskId();


        ProcessInstanceAssignUserRecord processInstanceAssignUserRecord =
                processNodeRecordAssignUserService.getOne(QueryWrapper.create().eq(ProcessInstanceAssignUserRecord::getTaskId, taskId)
                        .eq(ProcessInstanceAssignUserRecord::getUserId, UserUtil.getCurrentUserId())
                        .orderBy(ProcessInstanceAssignUserRecord::getCreateTime, false));

        //查询未执行的人员--待办人员
        R<List<TaskDto>> listR = CoreHttpUtil.queryTaskAssignee(processInstanceAssignUserRecord.getNodeId(),
                processInstanceAssignUserRecord.getProcessInstanceId(),
                false, processInstanceAssignUserRecord.getNodeUniqueId(), null);
        if (!listR.isOk()) {
            return R.fail(listR.getMsg());
        }
        List<TaskDto> taskDtoList = listR.getData();
        //过滤一下要减签的
        List<TaskDto> collect =
                taskDtoList.stream().filter(w -> targetUserIdList.contains(w.getAssign())).toList();


        if (collect.size() != targetUserIdList.size()) {
            List<String> userNameList = new ArrayList<>();


            Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(targetUserIdList), null);


            for (String s : targetUserIdList) {
                boolean b = collect.stream().anyMatch(w -> CharSequenceUtil.equals(w.getAssign(), s));
                if (b) {
                    continue;
                }
                UserDto user = userDtoMap.get(s);
                userNameList.add(user.getName());
            }

            return R.fail(CharSequenceUtil.format("用户：{}的任务非进行中，不能减签", CollUtil.join(userNameList, ",")));
        }

        //要删除的任务id集合
        List<String> taskIdList = collect.stream().map(TaskDto::getTaskId).collect(Collectors.toList());

        taskParamDto.setTargetTaskIdList(taskIdList);

        List<String> targetUserNameList = new ArrayList<>();

        Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(CollUtil.newHashSet(targetUserIdList), null);


        for (String s : targetUserIdList) {
            UserDto user = userDtoMap.get(s);
            targetUserNameList.add(user.getName());
        }
        taskParamDto.setTargetUserNameList(targetUserNameList);

        R<Object> r = CoreHttpUtil.delAssignee(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }

        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
                OperTypeEnum.DEL_ASSIGNEE.getValue(), "减少审批人", null);

        return R.success();
    }


    /**
     * 退回
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> reject(TaskParamDto taskParamDto) {
        taskParamDto.setUserId(UserUtil.getCurrentUserId());

        String taskId = taskParamDto.getTaskId();

        TaskResultDto taskResultDto = CoreHttpUtil.queryTask(taskId, UserUtil.getCurrentUserId(), TenantUtil.get()).checkOk();
        Boolean currentTask = taskResultDto.getCurrentTask();
        if (!currentTask) {
            return R.fail("任务不存在，请检查");
        }
        Integer nodeType = taskResultDto.getNodeType();
        if (NodeTypeEnum.GROUP_APPROVAL.getValue().intValue() == nodeType) {
            return R.fail("分组审批不支持驳回");
        }
        taskParamDto.setMainNodeId(taskResultDto.getMainNodeId());
        R<Object> r = CoreHttpUtil.reject(taskParamDto);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }


        processInstanceOperRecordService.saveRecord(UserUtil.getCurrentUserId(), taskParamDto,
                OperTypeEnum.REJECT.getValue(), "驳回任务", null);
        return R.success();
    }


    /**
     * 撤回
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> revoke(TaskParamDto taskParamDto) {
        //当前的任务id
        String currentUserId = UserUtil.getCurrentUserId();

        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);

        taskParamDto.setUserId(currentUserId);
        taskParamDto.setUserName(userDto.getName());


        String processInstanceId = taskParamDto.getProcessInstanceId();

        //判断流程是否进行中
        ProcessInstanceRecord processInstanceRecord = processInstanceRecordService.getOne(QueryWrapper.create().select(ProcessInstanceRecord::getId).eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceRecord::getStatus, ProcessInstanceRecordStatusEnum.JXZ.getValue()));
        if (processInstanceRecord == null) {
            return R.fail("流程已结束，不能撤回了");
        }


        //找到任务列表 这里有多个 是因为可能存在转办 委派 这样是同一个执行id 只是不同的人而已
        ProcessInstanceAssignUserRecord processInstanceAssignUserRecord =
                processInstanceAssignUserRecordService.getOne(QueryWrapper.create().eq(ProcessInstanceAssignUserRecord::getTaskId,
                        taskParamDto.getTaskId()));


        //已经完成的节点--用户已办任务节点
        ProcessInstanceNodeRecord processInstanceNodeRecord = processInstanceNodeRecordService.getOne(QueryWrapper.create().eq(ProcessInstanceNodeRecord::getProcessInstanceId, processInstanceId)
                .eq(ProcessInstanceNodeRecord::getNodeUniqueId, processInstanceAssignUserRecord.getNodeUniqueId()));
        //如果节点还是在进行中 则应该是从当前节点把任务撤销 不是撤回节点
        if (processInstanceNodeRecord.getStatus() == ProcessInstanceNodeRecordStatusEnum.JXZ.getValue().intValue()) {

            //这个节点是多实例节点 当前用户完成任务了 但是其他人没有完成任务 这个时候撤回 就是再添加当前用户到节点执行中
            R<Object> r = CoreHttpUtil.revokeAtCurrentNode(taskParamDto);

            if (!r.isOk()) {
                return R.fail(r.getMsg());
            }
            processInstanceOperRecordService.saveRecord(currentUserId, taskParamDto,
                    OperTypeEnum.REVOKE.getValue(), "撤回任务", null);
            return r;

        }



            //查询下级的节点
        NextNodeQueryVO nodeQueryVO = BizNodeUtil.queryNextNode(processInstanceNodeRecord.getProcessInstanceId(),
                processInstanceNodeRecord.getMainNodeId(), processInstanceNodeRecord.getStartTime());
        List<ProcessInstanceNodeRecord> nextNodeRecordList = nodeQueryVO.getProcessInstanceNodeRecordList();
        if (CollUtil.isEmpty(nextNodeRecordList)) {
            return R.fail("未找到下级节点，不能撤回");
        }
        //查询节点的唯一id
        Set<String> nodeUniqueIdSet = nextNodeRecordList.stream().map(ProcessInstanceNodeRecord::getNodeUniqueId).collect(Collectors.toSet());
        //查询所有的用户任务
        List<ProcessInstanceAssignUserRecord> instanceAssignUserRecordList = processInstanceAssignUserRecordService.queryChain()
                .in(ProcessInstanceAssignUserRecord::getNodeUniqueId, nodeUniqueIdSet)
                .eq(ProcessInstanceAssignUserRecord::getProcessInstanceId, processInstanceId)
                .list();
        if (CollUtil.isEmpty(instanceAssignUserRecordList)) {
            return R.fail("未找到下级节点，不能撤回");
        }
        //节点的执行id
        List<String> nodeUniqueIdList = new ArrayList<>(instanceAssignUserRecordList.stream().map(ProcessInstanceAssignUserRecord::getNodeUniqueId).collect(Collectors.toSet()));

        for (ProcessInstanceNodeRecord instanceNodeRecord : nextNodeRecordList) {
            //如果不是用户任务 直接不能撤回
            Integer nodeType = instanceNodeRecord.getNodeType();
            if (nodeType != NodeTypeEnum.APPROVAL.getValue().intValue()
                    && nodeType != NodeTypeEnum.HANDLE.getValue().intValue()
                    && nodeType != NodeTypeEnum.VOTE.getValue().intValue()
                    && nodeType != NodeTypeEnum.GROUP_APPROVAL.getValue().intValue()
            ) {
                return R.fail("下级节点非审批/办理节点，不能撤回");
            }
            //判断是否进行中

            if(!nodeUniqueIdList.contains(instanceNodeRecord.getNodeUniqueId())){
                continue;
            }
            if (instanceNodeRecord.getStatus() != ProcessInstanceNodeRecordStatusEnum.JXZ.getValue().intValue()) {
                return R.fail("审批节点已完成，不能撤回");
            }
        }
        //找到要撤回的节点id
        //如果是从网关里撤回，id就是网关id 否则就是节点id



        //根据节点的执行id 找到任务的执行id

        List<String> taskIdList = instanceAssignUserRecordList.stream().map(ProcessInstanceAssignUserRecord::getTaskId).collect(Collectors.toList());

        List<String> nodeIdList = new ArrayList<>(instanceAssignUserRecordList.stream().map(ProcessInstanceAssignUserRecord::getNodeId).collect(Collectors.toList()));


        RevokeTaskParamDto revokeTaskParamDto = new RevokeTaskParamDto();
        revokeTaskParamDto.setProcessInstanceId(processInstanceId);
        revokeTaskParamDto.setCurrentMainNodeId(processInstanceNodeRecord.getMainNodeId());
        revokeTaskParamDto.setNextNodeIdList(nodeIdList);
        revokeTaskParamDto.setNextTaskIdList(taskIdList);
        if (!nodeQueryVO.getContainGateway()) {
            revokeTaskParamDto.setNextMainNodeId(nodeQueryVO.getProcessInstanceNodeRecordList().get(0).getMainNodeId());
        } else {
            revokeTaskParamDto.setNextMainNodeId(nodeQueryVO.getGatewayId());
        }

        R<Object> r = CoreHttpUtil.revoke(revokeTaskParamDto);

        if (!r.isOk()) {
            throw new BusinessException(r.getMsg());
        }

        processInstanceOperRecordService.saveRecord(currentUserId, taskParamDto,
                OperTypeEnum.REVOKE.getValue(), "撤回任务", null);
        return r;
    }


    /**
     * 管理员设置执行人--转交
     *
     * @param adminHandOverDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> setAssigneeByAdmin(AdminHandOverDto adminHandOverDto) {
        String userId = UserUtil.getCurrentUserId();

        UserDto u = ApiStrategyFactory.getStrategy().getUser(userId, null);

        adminHandOverDto.setCurrentUserId(userId);
        adminHandOverDto.setCurrentUserName(u.getName());
        NodeUser user = adminHandOverDto.getUser();
        R<Object> r = CoreHttpUtil.setAssigneeByAdmin(adminHandOverDto);
        if (!r.isOk()) {
            return r;
        }
        for (TaskDto taskDto : adminHandOverDto.getTaskDtoList()) {
            TaskParamDto taskParamDto = new TaskParamDto();
            taskParamDto.setProcessInstanceId(taskDto.getProcessInstanceId());
            taskParamDto.setTaskId(taskDto.getTaskId());
            taskParamDto.setApproveDesc(CharSequenceUtil.format("管理员[{}]转交任务给:{}", adminHandOverDto.getCurrentUserName(),
                    user.getName()
            ));
            processInstanceOperRecordService.saveRecord(userId, taskParamDto,
                    OperTypeEnum.BACK_JOIN_ADMIN.getValue(), "管理员转交任务", null);
        }

        return r;
    }

    /**
     * 管理员撤销流程
     *
     * @param adminCancelProcessInstanceParam
     * @return
     */
    @Transactional
    @Override
    public R<Object> cancelProcessInstanceByAdmin(AdminCancelProcessInstanceParam adminCancelProcessInstanceParam) {
        String currentUserId = UserUtil.getCurrentUserId();
        ProcessInstanceParamDto jsonObject = new ProcessInstanceParamDto();
        jsonObject.setProcessInstanceIdList(CollUtil.newArrayList(adminCancelProcessInstanceParam.getProcessInstanceId()));
        jsonObject.setReason(adminCancelProcessInstanceParam.getReason());
        R<Object> r = CoreHttpUtil.stopProcessInstance(jsonObject);

        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        processInstanceOperRecordService.saveAdminCancelProcessRecord(currentUserId, adminCancelProcessInstanceParam.getProcessInstanceId(), adminCancelProcessInstanceParam.getReason());

        return R.success();
    }

    /**
     * 获取任务信息
     *
     * @param taskId 任务id
     * @return
     */
    @Override
    public R<Object> getTask(String taskId) {
        String userId = UserUtil.getCurrentUserId();

        //根据任务查询流程实例的租户id
        R<String> processTenantIdR = paramDataService.getParamValue(FlyFlowConstant.VariableKey.TASK_PROCESS_TENANT_ID, taskId, null);
        R<TaskResultDto> r = CoreHttpUtil.queryTask(taskId, userId, processTenantIdR.getData());
        if (!r.isOk()) {
            return R.fail(r.getMsg());
        }
        TaskResultDto taskResultDto = r.getData();
        Dict set = Dict.create()
                .set("nodeType", taskResultDto.getNodeType())
                .set("processInstanceId", taskResultDto.getProcessInstanceId())
                .set("flowId", taskResultDto.getFlowId())
                .set("mainNodeUniqueId", taskResultDto.getNodeUniqueId())
                .set("currentTask", taskResultDto.getCurrentTask());

        return R.success(set);
    }
}

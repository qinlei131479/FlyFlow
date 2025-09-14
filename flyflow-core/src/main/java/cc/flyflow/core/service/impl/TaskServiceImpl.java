package cc.flyflow.core.service.impl;

import cc.flyflow.common.constants.*;
import cc.flyflow.common.dto.*;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.UploadValue;
import cc.flyflow.common.dto.task.QueryTaskAssigneeDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.vote.VoteResultParamDto;
import cc.flyflow.common.service.core.ITaskService;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.core.cmd.AddMultiInstanceAfterCmd;
import cc.flyflow.core.cmd.InjectRevokeGatewayCmd;
import cc.flyflow.core.utils.ExecutionUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cc.flyflow.core.vo.TaskCommentDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.MultiInstanceLoopCharacteristics;
import org.flowable.bpmn.model.Process;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.*;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.task.Attachment;
import org.flowable.engine.task.Comment;
import org.flowable.task.api.DelegationState;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskInfo;
import org.flowable.task.api.TaskQuery;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.common.constants.FlyFlowConstant.MERGE_GATEWAY_FLAG;
import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.*;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-10-16 16:59
 */
@Component("taskServiceAtCore")
@Slf4j
public class TaskServiceImpl implements ITaskService {

    @Autowired
    private TaskService taskService;
    @Resource
    private HistoryService historyService;
    @Resource
    private RepositoryService repositoryService;

    @Resource
    private ManagementService managementService;


    @Resource
    private RuntimeService runtimeService;

    /**
     * 完成任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R complete(TaskParamDto taskParamDto) {

        Task task =
                taskService.createTaskQuery()
                        .taskTenantId(TenantUtil.get())
                        .taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }

        boolean approveResult = taskParamDto.getApproveResult();
        runtimeService.setVariableLocal(task.getExecutionId(), FlyFlowConstant.VariableKey.APPROVE_RESULT,
                approveResult);

        //非自动完成
        runtimeService.setVariableLocal(task.getExecutionId(),
                FlyFlowConstant.VariableKey.AUTO_COMPLETE_TASK, false);
        //保存任务类型
        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                approveResult ? TaskTypeEnum.PASS.getValue() : TaskTypeEnum.REFUSE.getValue());
        //保存变量
        if (approveResult) {
            taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_VARIABLES,
                    taskParamDto.getParamMap());
        }


        String descType = approveResult ? ApproveDescTypeEnum.PASS.getValue() : ApproveDescTypeEnum.REFUSE.getValue();
        String commentId = null;
        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(descType,
                    taskParamDto.getApproveDesc(),
                    taskParamDto.getUserId(), "提交任务并添加了评论", task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();
        } else {
            Comment comment = saveSysCommentToTask(descType, "提交任务", taskParamDto.getUserId(), task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();

        }
        //保存图片和文件
        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());
        //保存签名图片
        if (StrUtil.isNotBlank(taskParamDto.getSignUrl())) {
            taskService.createAttachment(ApproveAttachmentTypeEnum.SIGN_IMAGE.getValue(), task.getId(),
                    task.getProcessInstanceId(), FileUtil.getName(taskParamDto.getSignUrl())
                    , commentId, taskParamDto.getSignUrl());
        }

        //通过才设置变量
        if (approveResult) {
            Map<String, Object> paramMap = taskParamDto.getParamMap();
            taskService.complete(task.getId(), paramMap);
        } else {
            taskService.complete(task.getId());

        }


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
    public R completeHandleTask(TaskParamDto taskParamDto) {


        Task task =
                taskService.createTaskQuery()
                        .taskTenantId(TenantUtil.get())
                        .taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }


        //非自动完成
        runtimeService.setVariableLocal(task.getExecutionId(),
                FlyFlowConstant.VariableKey.AUTO_COMPLETE_TASK, false);
        //保存任务类型
        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.HANDLE.getValue());
        //保存变量
        {
            taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_VARIABLES,
                    taskParamDto.getParamMap());
        }


        String descType = ApproveDescTypeEnum.HANDLE.getValue();
        String commentId = null;
        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(descType,
                    taskParamDto.getApproveDesc(),
                    taskParamDto.getUserId(), "办理任务并添加了评论", task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();
        } else {
            Comment comment = saveSysCommentToTask(descType, "办理任务", taskParamDto.getUserId(), task.getId(),
                    task.getProcessInstanceId());
            commentId = comment.getId();

        }
        //保存图片和文件
        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());
        //保存签名图片
        if (StrUtil.isNotBlank(taskParamDto.getSignUrl())) {
            taskService.createAttachment(ApproveAttachmentTypeEnum.SIGN_IMAGE.getValue(), task.getId(),
                    task.getProcessInstanceId(), FileUtil.getName(taskParamDto.getSignUrl())
                    , commentId, taskParamDto.getSignUrl());
        }


        Map<String, Object> paramMap = taskParamDto.getParamMap();
        taskService.complete(task.getId(), paramMap);


        return R.success();
    }

    /**
     * 投票任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R completeVoteTask(TaskParamDto taskParamDto) {

        Task task =
                taskService.createTaskQuery()
                        .taskTenantId(TenantUtil.get())
                        .taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }

        //投票结果
        runtimeService.setVariableLocal(task.getExecutionId(),
                VOTE_RESULT, true);
        //非自动完成
        runtimeService.setVariableLocal(task.getExecutionId(),
                FlyFlowConstant.VariableKey.AUTO_COMPLETE_TASK, false);
        //保存任务类型
        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.VOTE.getValue());
        //保存变量
        {
            taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_VARIABLES,
                    taskParamDto.getParamMap());
        }
        //保存投票变量
        {
            taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.VOTE_TASK_VARIABLES,
                    taskParamDto.getVoteValue());
        }


        String descType = ApproveDescTypeEnum.VOTE.getValue();
        String commentId = null;
        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(descType,
                    taskParamDto.getApproveDesc(),
                    taskParamDto.getUserId(), "完成投票并添加了评论", task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();
        } else {
            Comment comment = saveSysCommentToTask(descType, "完成投票", taskParamDto.getUserId(), task.getId(),
                    task.getProcessInstanceId());
            commentId = comment.getId();

        }
        //保存图片和文件
        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());
        //保存签名图片
        if (StrUtil.isNotBlank(taskParamDto.getSignUrl())) {
            taskService.createAttachment(ApproveAttachmentTypeEnum.SIGN_IMAGE.getValue(), task.getId(),
                    task.getProcessInstanceId(), FileUtil.getName(taskParamDto.getSignUrl())
                    , commentId, taskParamDto.getSignUrl());
        }


        taskService.complete(task.getId());


        return R.success();
    }

    /**
     * 放弃投票任务--弃权
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R abstainVoteTask(TaskParamDto taskParamDto) {
        Task task =
                taskService.createTaskQuery()
                        .taskTenantId(TenantUtil.get())
                        .taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }
        //投票结果
        runtimeService.setVariableLocal(task.getExecutionId(),
                VOTE_RESULT, false);

        //非自动完成
        runtimeService.setVariableLocal(task.getExecutionId(),
                FlyFlowConstant.VariableKey.AUTO_COMPLETE_TASK, false);
        //保存任务类型
        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.ABSTAIN_VOTE.getValue());



        String descType = ApproveDescTypeEnum.ABSTAIN_VOTE.getValue();
        String commentId = null;
        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(descType,
                    taskParamDto.getApproveDesc(),
                    taskParamDto.getUserId(), "弃权并添加了评论", task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();
        } else {
            Comment comment = saveSysCommentToTask(descType, "弃权", taskParamDto.getUserId(), task.getId(),
                    task.getProcessInstanceId());
            commentId = comment.getId();

        }
        //保存图片和文件
        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());
        //保存签名图片
        if (StrUtil.isNotBlank(taskParamDto.getSignUrl())) {
            taskService.createAttachment(ApproveAttachmentTypeEnum.SIGN_IMAGE.getValue(), task.getId(),
                    task.getProcessInstanceId(), FileUtil.getName(taskParamDto.getSignUrl())
                    , commentId, taskParamDto.getSignUrl());
        }


        taskService.complete(task.getId());


        return R.success();
    }

    /**
     * 完成抢单任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R completeClaimTask(TaskParamDto taskParamDto) {

        Task task =
                taskService.createTaskQuery()
                        .taskTenantId(TenantUtil.get())
                        .taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }


        //非自动完成
        runtimeService.setVariableLocal(task.getExecutionId(),
                FlyFlowConstant.VariableKey.AUTO_COMPLETE_TASK, false);
        //保存任务类型
        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.CLAIM.getValue());
        //保存变量
        {
            taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_VARIABLES,
                    taskParamDto.getParamMap());
        }


        String descType = ApproveDescTypeEnum.COMPLETE_CLAIM.getValue();
        String commentId = null;
        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(descType,
                    taskParamDto.getApproveDesc(),
                    taskParamDto.getUserId(), "完成抢单任务并添加了评论", task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();
        } else {
            Comment comment = saveSysCommentToTask(descType, "完成抢单任务", taskParamDto.getUserId(), task.getId(),
                    task.getProcessInstanceId());
            commentId = comment.getId();

        }
        //保存图片和文件
        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());
        //保存签名图片
        if (StrUtil.isNotBlank(taskParamDto.getSignUrl())) {
            taskService.createAttachment(ApproveAttachmentTypeEnum.SIGN_IMAGE.getValue(), task.getId(),
                    task.getProcessInstanceId(), FileUtil.getName(taskParamDto.getSignUrl())
                    , commentId, taskParamDto.getSignUrl());
        }


        Map<String, Object> paramMap = taskParamDto.getParamMap();
        taskService.complete(task.getId(), paramMap);


        return R.success();
    }

    /**
     * 抢单
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R claimTask(TaskParamDto taskParamDto) {

        Task task =
                taskService.createTaskQuery()
                        .taskTenantId(TenantUtil.get())
                        .taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }

        String assignee = task.getAssignee();
        if (StrUtil.isNotBlank(assignee)) {
            return R.fail("当前任务已被分配，无法抢单");
        }

        String userId = taskParamDto.getUserId();

        Comment comment = saveSysCommentToTask(ApproveDescTypeEnum.CLAIM.getValue(), StrUtil.format("抢单成功"
        ), userId, task.getId(), task.getProcessInstanceId());
        taskService.claim(taskParamDto.getTaskId(), userId);

        return R.success();
    }

    /**
     * 退单
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R unclaimTask(TaskParamDto taskParamDto) {
        Task task =
                taskService.createTaskQuery()
                        .taskTenantId(TenantUtil.get())
                        .taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }

        String assignee = task.getAssignee();
        if(!StrUtil.equals(assignee,taskParamDto.getUserId())){
            //不是同一个人
            return R.fail("您无权限退单");
        }


        String descType = ApproveDescTypeEnum.UN_CLAIM.getValue();
        String commentId = null;
        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(descType,
                    taskParamDto.getApproveDesc(),
                    taskParamDto.getUserId(), "退单成功并添加了评论", task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();
        } else {
            Comment comment = saveSysCommentToTask(descType, "退单成功", taskParamDto.getUserId(), task.getId(),
                    task.getProcessInstanceId());
            commentId = comment.getId();

        }
        //保存图片和文件
        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());
        //保存签名图片
        if (StrUtil.isNotBlank(taskParamDto.getSignUrl())) {
            taskService.createAttachment(ApproveAttachmentTypeEnum.SIGN_IMAGE.getValue(), task.getId(),
                    task.getProcessInstanceId(), FileUtil.getName(taskParamDto.getSignUrl())
                    , commentId, taskParamDto.getSignUrl());
        }


        taskService.unclaim(taskParamDto.getTaskId());

        return R.success();
    }

    /**
     * 完成任务签署合同
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R completeSignContractTask(TaskParamDto taskParamDto) {
        Task task =
                taskService.createTaskQuery().taskTenantId(TenantUtil.get()).taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }


        boolean approveResult = taskParamDto.getApproveResult();
        runtimeService.setVariableLocal(task.getExecutionId(), FlyFlowConstant.VariableKey.SIGN_CONTRACT_RESULT,
                approveResult);

        //非自动完成
        runtimeService.setVariableLocal(task.getExecutionId(),
                FlyFlowConstant.VariableKey.AUTO_COMPLETE_TASK, false);
        //保存任务类型


        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.COMPLETE_SIGN_CONTRACT.getValue());

        String descType = ApproveDescTypeEnum.SIGN_CONTRACT.getValue();

        Comment comment = saveSysCommentToTask(descType, "完成合同签署", taskParamDto.getUserId(), task.getId(),
                task.getProcessInstanceId());
        if (approveResult) {
            taskService.createAttachment(ApproveAttachmentTypeEnum.CONTRACT.getValue(), task.getId(),
                    task.getProcessInstanceId(), null
                    , null, taskParamDto.getContractUrl());
        }


        taskService.complete(task.getId());

        return R.success();
    }

    /**
     * 查询签署合同的信息
     *
     * @param taskIdList
     * @return
     */
    @Override
    public R<Map<String, SignContractInfoDto>> queryTaskSignContractInfo(List<String> taskIdList) {

        Map<String, SignContractInfoDto> map = new HashMap<>();

        for (String s : taskIdList) {


            List<Attachment> attachmentList = taskService.getTaskAttachments(s);

            Object result = null;
            Date finishTime = null;
            {
                Task task = taskService.createTaskQuery().taskTenantId(TenantUtil.get()).taskId(s).singleResult();
                if (task != null) {
                    result = runtimeService.getVariableLocal(task.getExecutionId(),
                            FlyFlowConstant.VariableKey.SIGN_CONTRACT_RESULT);

                } else {
                    HistoricTaskInstance historicTaskInstance =
                            historyService.createHistoricTaskInstanceQuery().taskTenantId(TenantUtil.get()).taskId(s).singleResult();

                    HistoricVariableInstance historicVariableInstance = historyService.createHistoricVariableInstanceQuery()
                            .executionId(historicTaskInstance.getExecutionId())
                            .variableName(FlyFlowConstant.VariableKey.SIGN_CONTRACT_RESULT).singleResult();


                    if (historicVariableInstance != null) {
                        result = historicVariableInstance.getValue();
                    }


                    if (historicTaskInstance != null) {
                        finishTime = historicTaskInstance.getEndTime();

                    }
                }
            }


            SignContractInfoDto signContractInfoDto = new SignContractInfoDto();
            signContractInfoDto.setResult(Convert.toBool(result));
            signContractInfoDto.setFinishTime(finishTime);
            Attachment attachment = attachmentList.stream().filter(w -> StrUtil.equals(ApproveAttachmentTypeEnum.CONTRACT.getValue(),
                    w.getType())).findAny().orElse(null);
            if (attachment != null) {
                signContractInfoDto.setUrl(attachment.getUrl());
            }
            map.put(s, signContractInfoDto);

        }
        return R.success(map);
    }

    /**
     * 委派任务
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R delegateTask(TaskParamDto taskParamDto) {

        Task task = taskService.createTaskQuery().taskTenantId(TenantUtil.get()).taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }
        //判断是否有人在处理了
        long count = taskService.createTaskQuery().taskTenantId(TenantUtil.get())
                .processInstanceId(task.getProcessInstanceId())
                .taskAssignee(taskParamDto.getTargetUserId())
                .taskDefinitionKey(task.getTaskDefinitionKey())
                .active()
                .count();
        if (count > 0) {
            return R.fail("目标人已经是该节点处理人，不能再次设置为处理人");
        }


        String commentId = null;

        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(ApproveDescTypeEnum.FRONT_JOIN.getValue(),
                    taskParamDto.getApproveDesc(), taskParamDto.getUserId(),
                    StrUtil.format("委派任务给:[{}]并添加了评论",
                            taskParamDto.getTargetUserName()
                    ), task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();

        } else {
            Comment comment = saveSysCommentToTask(ApproveDescTypeEnum.FRONT_JOIN.getValue(), StrUtil.format("委派任务给:{}",
                    taskParamDto.getTargetUserName()
            ), taskParamDto.getUserId(), task.getId(), task.getProcessInstanceId());

            commentId = comment.getId();

        }
        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());


        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.FRONT_JOIN.getValue()
        );


        //设置变量
//        taskService.setVariables(taskParamDto.getTaskId(), taskParamDto.getParamMap());

        taskService.delegateTask(taskParamDto.getTaskId(), taskParamDto.getTargetUserId());
        return R.success();
    }

    /**
     * 加签任务完成
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R resolveTask(TaskParamDto taskParamDto) {

        Task task = taskService.createTaskQuery().taskTenantId(TenantUtil.get()).taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }


        String commentId = null;
        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(ApproveDescTypeEnum.RESOLVE.getValue(), taskParamDto.getApproveDesc(), taskParamDto.getUserId(),
                    "完成任务并添加了评论", task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();

        } else {
            Comment comment = saveSysCommentToTask(ApproveDescTypeEnum.RESOLVE.getValue(), StrUtil.format("完成任务"
            ), taskParamDto.getUserId(), task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();

        }

        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());


        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.RESOLVE.getValue()
        );
        //不能搞 因为涉及多实例
        // taskService.setVariable(task.getId(), FLOW_UNIQUE_ID, IdUtil.fastSimpleUUID());

        taskService.resolveTask(taskParamDto.getTaskId(), taskParamDto.getParamMap());
        return R.success();
    }

    /**
     * 转交
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R setAssignee(TaskParamDto taskParamDto) {


        Task task = taskService.createTaskQuery().taskTenantId(TenantUtil.get()).taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }
        //判断是否有人在处理了
        long count = taskService.createTaskQuery().taskTenantId(TenantUtil.get())
                .processInstanceId(task.getProcessInstanceId())
                .taskAssignee(taskParamDto.getTargetUserId())
                .taskDefinitionKey(task.getTaskDefinitionKey())
                .active()
                .count();
        if (count > 0) {
            return R.fail("目标人已经是该节点处理人，不能再次设置为处理人");
        }


        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.BACK_JOIN.getValue()
        );
        String commentId = null;
        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(ApproveDescTypeEnum.BACK_JOIN.getValue(), taskParamDto.getApproveDesc(), taskParamDto.getUserId(),
                    StrUtil.format("转办任务给:[{}]并添加了评论",
                            taskParamDto.getTargetUserName()
                    ), task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();

        } else {
            Comment comment = saveSysCommentToTask(ApproveDescTypeEnum.BACK_JOIN.getValue(), StrUtil.format("转办任务给:{}",
                    taskParamDto.getTargetUserName()
            ), taskParamDto.getUserId(), task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();

        }
        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());


        //设置变量
//        taskService.setVariables(taskParamDto.getTaskId(), taskParamDto.getParamMap());
        taskService.setAssignee(taskParamDto.getTaskId(), taskParamDto.getTargetUserId());

        return R.success();
    }

    /**
     * 删除执行人
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R delAssignee(TaskParamDto taskParamDto) {


        Task task = taskService.createTaskQuery().taskTenantId(TenantUtil.get()).taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }

        Map<String, UserTask> allUserTaskMap = getAllUserTaskMap(task.getProcessDefinitionId());
        UserTask userTaskModel = allUserTaskMap.get(task.getTaskDefinitionKey());
        if (!userTaskModel.hasMultiInstanceLoopCharacteristics()) {
            return R.fail("非多实例任务，不能减签");
        }

        MultiInstanceLoopCharacteristics loopCharacteristics = userTaskModel.getLoopCharacteristics();
        if (loopCharacteristics.isSequential()) {
            return R.fail("串行多实例不支持减签");
        }
        //判断是否有人在处理了
        long count = taskService.createTaskQuery().taskTenantId(TenantUtil.get())
                .processInstanceId(task.getProcessInstanceId())
                .taskAssigneeIds(taskParamDto.getTargetUserIdList())
                .taskDefinitionKey(task.getTaskDefinitionKey())
                .active()
                .count();
        if (count <= 0) {
            return R.fail("减签人已经不是该节点处理人，不能减签");
        }


        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.DEL_ASSIGNEE.getValue()
        );
        String userId = taskParamDto.getUserId();
        String targetUserName = CollUtil.join(taskParamDto.getTargetUserNameList(), ",");

        String commentId = null;
        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(ApproveDescTypeEnum.DEL_ASSIGNEE.getValue(), taskParamDto.getApproveDesc(), userId,
                    StrUtil.format("减签任务:[{}]并添加了评论",
                            targetUserName
                    ), task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();

        } else {
            Comment comment = saveSysCommentToTask(ApproveDescTypeEnum.DEL_ASSIGNEE.getValue(), StrUtil.format("减签任务:{}",
                    targetUserName
            ), userId, task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();

        }
        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());

        List<String> targetExecutionIdList = taskParamDto.getTargetExecutionIdList();
        for (String s : targetExecutionIdList) {
            runtimeService.deleteMultiInstanceExecution(s, false);

        }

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
    public R addAssignee(TaskParamDto taskParamDto) {


        Task task = taskService.createTaskQuery().taskTenantId(TenantUtil.get()).taskId(taskParamDto.getTaskId()).singleResult();
        if (task == null) {
            return R.fail("任务不存在");
        }
        Map<String, UserTask> allUserTaskMap = getAllUserTaskMap(task.getProcessDefinitionId());
        UserTask userTaskModel = allUserTaskMap.get(task.getTaskDefinitionKey());
        if (!userTaskModel.hasMultiInstanceLoopCharacteristics()) {
            return R.fail("非多实例任务，不能加签");
        }

        MultiInstanceLoopCharacteristics loopCharacteristics = userTaskModel.getLoopCharacteristics();

        //判断是否有人在处理了
        long count = taskService.createTaskQuery().taskTenantId(TenantUtil.get())
                .processInstanceId(task.getProcessInstanceId())
                .taskAssigneeIds(taskParamDto.getTargetUserIdList())
                .taskDefinitionKey(task.getTaskDefinitionKey())
                .active()
                .count();
        if (count > 0) {
            return R.fail("加签人已经是该节点处理人，不能加签了");
        }


//        taskService.setVariables(task.getId(), taskParamDto.getParamMap());

        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.ADD_ASSIGNEE.getValue()
        );
        String userId = taskParamDto.getUserId();
        String targetUserName = CollUtil.join(taskParamDto.getTargetUserNameList(), ",");
        String commentId = null;

        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(ApproveDescTypeEnum.ADD_ASSIGNEE.getValue(), taskParamDto.getApproveDesc(), userId,
                    StrUtil.format("加签任务给:[{}]并添加了评论",
                            targetUserName
                    ), task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();

        } else {
            Comment comment = saveSysCommentToTask(ApproveDescTypeEnum.ADD_ASSIGNEE.getValue(), StrUtil.format("加签任务给:{}",
                    targetUserName
            ), userId, task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();

        }

        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());

        List<String> targetUserIdList = taskParamDto.getTargetUserIdList();

        if (loopCharacteristics.isSequential()) {
            //顺签 后加签

            AddMultiInstanceAfterCmd addMultiInstanceAfterCmd = new AddMultiInstanceAfterCmd(
                    task.getId(), taskParamDto.getTargetUserIdList());
            managementService.executeCommand(addMultiInstanceAfterCmd);

            return R.success();
        }else{
            for (String s : targetUserIdList) {

                runtimeService.addMultiInstanceExecution(task.getTaskDefinitionKey(), task.getProcessInstanceId(),
                        Collections.singletonMap(loopCharacteristics.getElementVariable(), s)
                );
            }
        }



        return R.success();
    }

    /**
     * 驳回
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R reject(TaskParamDto taskParamDto) {

        String taskId = taskParamDto.getTaskId();

        TaskQuery taskQuery = taskService.createTaskQuery().taskTenantId(TenantUtil.get());
        Task task = taskQuery.taskId(taskId).singleResult();

        if (task == null) {
            return R.fail("任务不存在");
        }

        if (task.isSuspended()) {
            return R.fail("任务处于挂起状态");
        }

        //判断 如果有其他人已经完成任务 则不能驳回
        String executionId = task.getExecutionId();
        {
            List<String> sameLevelExecutionIdList = ExecutionUtil.getSameLevelExecutionIdList(executionId);
            if (sameLevelExecutionIdList.size() > 1) {

                List<HistoricTaskInstance> list = historyService.createHistoricTaskInstanceQuery()
                        .taskTenantId(TenantUtil.get())
                        .taskDefinitionKey(task.getTaskDefinitionKey())
                        .processInstanceId(task.getProcessInstanceId())
                        .finished()
                        .list();
                for (HistoricTaskInstance historicTaskInstance : list) {
                    String executionId1 = historicTaskInstance.getExecutionId();
                    if (sameLevelExecutionIdList.contains(executionId1)) {
                        return R.fail("该节点有人完成任务了，不允许驳回");
                    }
                }
            }


        }

        // 当前任务 task
        String targetKey = taskParamDto.getTargetNodeId();

        if (StrUtil.equals(targetKey, FlyFlowConstant.VariableKey.START_NODE)) {
            targetKey = StrUtil.format("{}_user_task", targetKey);
            runtimeService.setVariable(executionId,
                    FlyFlowConstant.VariableKey.REJECT_TO_STARTER_NODE, true);
        }
        runtimeService.setVariable(executionId, StrUtil.format(NODE_JUMP_KEY, targetKey), task.getTaskDefinitionKey());
        runtimeService.setVariableLocal(executionId, FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.REJECT.getValue());

        taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                TaskTypeEnum.REJECT.getValue()
        );

        //判断是自动跳回
        if (Convert.toBool(taskParamDto.getJumpBack(), false)) {
            runtimeService.setVariable(executionId, StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, targetKey),
                    taskParamDto.getNodeId());

        }

        String commentId = null;

        if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
            Comment comment = saveUserCommentToTask(ApproveDescTypeEnum.REJECT.getValue(), taskParamDto.getApproveDesc(), taskParamDto.getUserId(),
                    "驳回了任务并添加了评论", task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();
        } else {
            Comment comment = saveSysCommentToTask(ApproveDescTypeEnum.REJECT.getValue(), "驳回了任务", taskParamDto.getUserId(), task.getId(), task.getProcessInstanceId());
            commentId = comment.getId();

        }
        saveAttachment(taskParamDto, commentId, task.getId(), task.getProcessInstanceId());

        runtimeService.createChangeActivityStateBuilder()
                .processInstanceId(taskParamDto.getProcessInstanceId())
                .moveActivityIdTo(task.getTaskDefinitionKey(),targetKey)
                .changeState();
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
    public R revoke(TaskParamDto taskParamDto) {


        String targetKey = taskParamDto.getTargetNodeId();

        String processInstanceId = taskParamDto.getProcessInstanceId();

        List<String> taskIdList = taskParamDto.getTaskIdList();

        List<Task> taskList =
                taskService.createTaskQuery().taskTenantId(TenantUtil.get()).processInstanceId(processInstanceId).taskIds(taskIdList).active().list();
        if (taskList.size() != taskIdList.size()) {
            return R.fail("有已完成的任务，不能撤回");
        }

        for (Task task : taskList) {

            if (task.isSuspended()) {
                return R.fail("有任务处于挂起状态");
            }

        }


        runtimeService.setVariable(processInstanceId, StrUtil.format(NODE_JUMP_KEY, targetKey), taskParamDto.getNodeId());


        String gatewayId = StrUtil.format("REVOKE_{}{}{}", DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN),
                RandomUtil.randomString(6), MERGE_GATEWAY_FLAG);

        // 当前任务 task

        if (StrUtil.equals(targetKey, FlyFlowConstant.VariableKey.START_NODE)) {
            targetKey = StrUtil.format("{}_user_task", targetKey);
            runtimeService.setVariable(processInstanceId,
                    FlyFlowConstant.VariableKey.REJECT_TO_STARTER_NODE, true);
        }

        for (Task task : taskList) {
            runtimeService.setVariableLocal(task.getExecutionId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                    TaskTypeEnum.REVOKE.getValue());

            taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                    TaskTypeEnum.REVOKE.getValue()
            );


            if (StrUtil.isNotBlank(taskParamDto.getApproveDesc())) {
                saveUserCommentToTask(ApproveDescTypeEnum.REVOKE.getValue(), taskParamDto.getApproveDesc(), taskParamDto.getUserId(),
                        StrUtil.format("[{}]撤回了任务并添加了评论", taskParamDto.getUserName()), task.getId(), task.getProcessInstanceId());
            } else {
                saveSysCommentToTask(ApproveDescTypeEnum.REVOKE.getValue(), StrUtil.format("[{}]撤回了任务",
                                taskParamDto.getUserName()),
                        taskParamDto.getUserId(),
                        task.getId(),
                        task.getProcessInstanceId());
            }
        }


        //创建节点
        managementService.executeCommand(new InjectRevokeGatewayCmd(processInstanceId, null, targetKey, gatewayId));


        List<String> nodeIdList = taskParamDto.getNodeIdList();


        runtimeService.createChangeActivityStateBuilder()
                .processInstanceId(processInstanceId)
                .moveActivityIdsToSingleActivityId(nodeIdList, gatewayId)
                .changeState();
        return R.success();
    }

    /**
     * 当前节点撤回
     *
     * @param taskParamDto 撤回参数对象
     * @return
     */
    @Transactional
    @Override
    public R revokeAtCurrentNode(TaskParamDto taskParamDto) {


        String processInstanceId = taskParamDto.getProcessInstanceId();

        String taskId = taskParamDto.getTaskId();

        String tenantId = TenantUtil.get();
        HistoricTaskInstance historicTaskInstance = historyService.createHistoricTaskInstanceQuery().taskTenantId(tenantId)
                .processInstanceId(processInstanceId)
                .taskId(taskId).singleResult();
        if (historicTaskInstance == null) {
            return R.fail("当前任务未完成，不能撤回");
        }

        //判断当前任务下的节点下是否还有其他未完成的任务
        long count = taskService.createTaskQuery().taskTenantId(tenantId)
                .processInstanceId(processInstanceId)
                .active()
                .taskDefinitionKey(historicTaskInstance.getTaskDefinitionKey())
                .count();
        if (count <= 0) {
            return R.fail("当前节点下没有进行中的任务了，不能撤回");
        }

        //加签
        Map<String, UserTask> allUserTaskMap = getAllUserTaskMap(historicTaskInstance.getProcessDefinitionId());
        UserTask userTaskModel = allUserTaskMap.get(historicTaskInstance.getTaskDefinitionKey());
        if (!userTaskModel.hasMultiInstanceLoopCharacteristics()) {
            return R.fail("非多实例任务，不能加签");
        }

        MultiInstanceLoopCharacteristics loopCharacteristics = userTaskModel.getLoopCharacteristics();
        if (loopCharacteristics.isSequential()) {
            return R.fail("串行多实例不支持撤回");
        }
        //判断当前节点已经有执行中的用户了 不能再次撤回
        long userCount = taskService.createTaskQuery()
                .taskTenantId(tenantId)
                .processInstanceId(processInstanceId)
                .active()
                .taskAssignee(taskParamDto.getUserId())
                .taskDefinitionKey(historicTaskInstance.getTaskDefinitionKey())
                .count();
        if (userCount > 0) {
            return R.fail("当前任务已经撤回，无法再次撤回");
        }
        runtimeService.addMultiInstanceExecution(historicTaskInstance.getTaskDefinitionKey(), processInstanceId,
                Collections.singletonMap(loopCharacteristics.getElementVariable(), taskParamDto.getUserId())
        );


        //删除评论
        taskService.deleteComments(taskId, processInstanceId);

        return R.success();
    }

    private Map<String, UserTask> getAllUserTaskMap(String processDefinitionId) {
        ProcessDefinition processDefinition = repositoryService
                .createProcessDefinitionQuery()
                .processDefinitionTenantId(TenantUtil.get())
                .processDefinitionId(processDefinitionId).singleResult();
        BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinition.getId());
        Process process = bpmnModel.getProcesses().get(0);
        return process.findFlowElementsOfType(UserTask.class)
                .stream().collect(Collectors.toMap(UserTask::getId, a -> a, (k1, k2) -> k1));
    }

    private void saveAttachment(TaskParamDto taskParamDto, String commentId, String taskId, String processInstanceId) {

        log.info("保存附件的任务id：{}", taskId);
        List<UploadValue> approveImageList = taskParamDto.getApproveImageList();
        List<UploadValue> approveFileList = taskParamDto.getApproveFileList();
        if (CollUtil.isNotEmpty(approveImageList)) {
            for (UploadValue uploadValue : approveImageList) {
                taskService.createAttachment(ApproveAttachmentTypeEnum.IMAGE.getValue(), taskId,
                        processInstanceId, uploadValue.getName()
                        , commentId, uploadValue.getUrl());


            }

        }
        if (CollUtil.isNotEmpty(approveFileList)) {
            for (UploadValue uploadValue : approveFileList) {
                taskService.createAttachment(ApproveAttachmentTypeEnum.FILE.getValue(), taskId,
                        processInstanceId, uploadValue.getName()
                        , commentId, uploadValue.getUrl());

            }

        }
    }

    private Comment saveUserCommentToTask(String type, String desc, String userId, String descTitle, String taskId, String processInstanceId) {

        TaskCommentDto taskCommentDto = TaskCommentDto.builder().content(desc).title(descTitle).sys(false).userId(userId).build();
        Comment comment = taskService.addComment(taskId, processInstanceId,
                type, JsonUtil.toJSONString(taskCommentDto));
        return comment;


    }

    private Comment saveSysCommentToTask(String type, String desc, String userId, String taskId, String processInstanceId) {
        TaskCommentDto taskCommentDto = TaskCommentDto.builder().content(desc).sys(true).userId(userId).build();

        Comment comment = taskService.addComment(taskId, processInstanceId,
                type, JsonUtil.toJSONString(taskCommentDto));
        return comment;


    }

    /**
     * 查询任务
     *
     * @param taskId
     * @param userId
     * @param tenantId
     * @return
     */
    @Override
    public R queryTask(String taskId, String userId, String processTenantId) {


        DelegationState delegationState = null;


        //实例id
        String processInstanceId = null;
        Object delegateVariable = false;


        String processDefinitionId = null;

        //nodeid
        String taskDefinitionKey = null;
        String executionId = null;
        String flowUniqueId = null;
        String nodeUniqueId = null;
        String assignee = null;
        String nodeName = null;

        boolean taskExist = true;

        Date dueDate = null;

        String tenantId = TenantUtil.get();
        Map<String, Object> variableAll = new HashMap<>();


        {
            TaskQuery taskQuery = taskService.createTaskQuery().taskTenantId(tenantId);

            Task task = taskQuery.taskId(taskId).singleResult();
            if (task == null) {
                HistoricTaskInstance historicTaskInstance =
                        historyService.createHistoricTaskInstanceQuery().taskId(taskId).singleResult();
                if (historicTaskInstance == null) {
                    return R.fail("任务不存在");
                }
                taskExist = false;
                taskDefinitionKey = historicTaskInstance.getTaskDefinitionKey();
                nodeName = historicTaskInstance.getName();
                processInstanceId = historicTaskInstance.getProcessInstanceId();
                executionId = historicTaskInstance.getExecutionId();
                assignee = historicTaskInstance.getAssignee();
                dueDate = historicTaskInstance.getDueDate();
                processDefinitionId = historicTaskInstance.getProcessDefinitionId();
                List<HistoricVariableInstance> list = historyService.createHistoricVariableInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .taskId(taskId)
                        .list();
                HistoricVariableInstance historicVariableInstanceOfFlowUniqueId = list.stream().filter(w -> StrUtil.equals(w.getVariableName(), FLOW_UNIQUE_ID)).findFirst().orElse(null);
                HistoricVariableInstance historicVariableInstanceOfNodeUniqueId = list.stream().filter(w -> StrUtil.equals(w.getVariableName(), NODE_UNIQUE_ID)).findFirst().orElse(null);
                flowUniqueId = historicVariableInstanceOfFlowUniqueId == null ? null : Convert.toStr(historicVariableInstanceOfFlowUniqueId.getValue());

                nodeUniqueId = historicVariableInstanceOfNodeUniqueId == null ? null : Convert.toStr(historicVariableInstanceOfNodeUniqueId.getValue());

                for (HistoricVariableInstance historicVariableInstance : list) {
                    variableAll.put(historicVariableInstance.getVariableName(),historicVariableInstance.getValue());
                }

            } else {
                processDefinitionId = task.getProcessDefinitionId();
                taskDefinitionKey = task.getTaskDefinitionKey();
                delegationState = task.getDelegationState();
                processInstanceId = task.getProcessInstanceId();
                executionId = task.getExecutionId();
                nodeName = task.getName();
                assignee = task.getAssignee();
                dueDate = task.getDueDate();
                delegateVariable = taskService.getVariableLocal(taskId, "delegate");

                flowUniqueId = taskService.getVariable(taskId, FLOW_UNIQUE_ID, String.class);
                nodeUniqueId = taskService.getVariable(taskId, NODE_UNIQUE_ID, String.class);

            }
        }




        //表单处理


        if (taskExist) {


            Map<String, Object> variables = taskService.getVariables(taskId);
            variableAll.putAll(variables);

        }
        if(StrUtil.isBlank(processTenantId)){
            processTenantId = MapUtil.getStr(variableAll, FlyFlowConstant.VariableKey.PROCESS_TENANT_ID);

        }



        //流程id
        String flowId = FlowableUtils.getFlowId(processDefinitionId, StrUtil.blankToDefault(processTenantId, tenantId));


        TaskResultDto taskResultDto = new TaskResultDto();
        taskResultDto.setFlowId(flowId);
        taskResultDto.setTaskTenantId(tenantId);
        taskResultDto.setProcessTenantId(StrUtil.blankToDefault(processTenantId, tenantId));
        taskResultDto.setUserId(assignee);
        taskResultDto.setDueDate(dueDate);
        taskResultDto.setNodeId(taskDefinitionKey);
        taskResultDto.setNodeType(MapUtil.getInt(variableAll, NODE_TYPE));
        taskResultDto.setNodeName(nodeName);
        taskResultDto.setCurrentTask(taskExist && StrUtil.equals(userId, assignee));
        taskResultDto.setExecutionId(executionId);
        taskResultDto.setDelegate(Convert.toBool(delegateVariable, false));
        taskResultDto.setVariableAll(variableAll);
        taskResultDto.setProcessInstanceId(processInstanceId);
        taskResultDto.setNodeUniqueId(nodeUniqueId);
        taskResultDto.setFrontJoinTask(delegationState == null ? false : StrUtil.equals(delegationState.toString(), FlyFlowConstant.VariableKey.PENDING));
        taskResultDto.setFlowUniqueId(flowUniqueId);

        return R.success(taskResultDto);
    }

    /**
     * 根据执行id查询所有的任务id
     *
     * @param executionId
     * @return
     */
    @Override
    public R<List<String>> queryTaskIdListByExecutionId(String executionId) {
        TaskQuery taskQuery = taskService.createTaskQuery();
        List<Task> taskList = taskQuery.executionId(executionId).list();
        List<String> collect = taskList.stream().map(TaskInfo::getId).collect(Collectors.toList());
        return R.success(collect);
    }

    /**
     * 查询任务评论
     *
     * @param paramDto
     * @return
     */
    @Override
    public R queryTaskComments(VariableQueryParamDto paramDto) {


        String taskId = paramDto.getTaskId();


        List<Comment> taskComments = new ArrayList<>();


        for (String s : IBaseEnum.getAllValueList(ApproveDescTypeEnum.class)) {
            List<Comment> approveDescList = taskService.getTaskComments(taskId, s);
            taskComments.addAll(approveDescList);


        }

        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();

        //查询所有的附件
        List<Attachment> taskAttachments = taskService.getTaskAttachments(taskId);


        List<SimpleApproveDescDto> simpleApproveDescDtoList = getApproveDescDtoList(taskComments, taskAttachments,task.getTenantId());
        return R.success(simpleApproveDescDtoList);
    }

    private static List<SimpleApproveDescDto> getApproveDescDtoList(List<Comment> taskComments, List<Attachment> taskAttachments, String tenantId) {
        List<SimpleApproveDescDto> simpleApproveDescDtoList = new ArrayList<>();


        for (Comment comment : taskComments) {
            String id = comment.getId();
            Date time = comment.getTime();
            String fullMessage = comment.getFullMessage();
            TaskCommentDto taskCommentDto = JsonUtil.parseObject(fullMessage, TaskCommentDto.class);


            String userId = taskCommentDto.getUserId();
            Boolean isSys = taskCommentDto.getSys();


            SimpleApproveDescDto simpleApproveDescDto = new SimpleApproveDescDto();
            simpleApproveDescDto.setDate(time);
            simpleApproveDescDto.setMsgId(id);
            simpleApproveDescDto.setSys(isSys);
            simpleApproveDescDto.setUserId(userId);
            simpleApproveDescDto.setType(comment.getType());
            simpleApproveDescDto.setMessage(fullMessage);
            simpleApproveDescDto.setTenantId(tenantId);


            //图片文件
            {
                List<Attachment> collect = taskAttachments.stream()
                        .filter(w -> StrUtil.equals(w.getDescription(), id))
                        .filter(w -> StrUtil.equals(w.getType(), ApproveAttachmentTypeEnum.IMAGE.getValue()))
                        .collect(Collectors.toList());
                List<UploadValue> approveImageList = new ArrayList<>();
                for (Attachment attachment : collect) {
                    UploadValue uploadValue = new UploadValue();
                    uploadValue.setUrl(attachment.getUrl());
                    uploadValue.setName(attachment.getName());
                    approveImageList.add(uploadValue);
                }
                simpleApproveDescDto.setApproveImageList(approveImageList);
            }

            {
                List<Attachment> collect = taskAttachments.stream()
                        .filter(w -> StrUtil.equals(w.getDescription(), id))
                        .filter(w -> StrUtil.equals(w.getType(), ApproveAttachmentTypeEnum.FILE.getValue()))
                        .collect(Collectors.toList());
                List<UploadValue> approveImageList = new ArrayList<>();
                for (Attachment attachment : collect) {
                    UploadValue uploadValue = new UploadValue();
                    uploadValue.setUrl(attachment.getUrl());
                    uploadValue.setName(attachment.getName());
                    approveImageList.add(uploadValue);
                }
                simpleApproveDescDto.setApproveFileList(approveImageList);
            }

            {
                List<Attachment> collect = taskAttachments.stream()
                        .filter(w -> StrUtil.equals(w.getDescription(), id))
                        .filter(w -> StrUtil.equals(w.getType(), ApproveAttachmentTypeEnum.SIGN_IMAGE.getValue()))
                        .collect(Collectors.toList());

                simpleApproveDescDto.setSignUrlList(collect.stream().map(Attachment::getUrl).collect(Collectors.toList()));
            }
            //合同
            {
                List<Attachment> collect = taskAttachments.stream()
                        .filter(w -> StrUtil.equals(w.getType(), ApproveAttachmentTypeEnum.CONTRACT.getValue()))
                        .collect(Collectors.toList());
                List<String> collect1 = collect.stream().map(Attachment::getUrl).collect(Collectors.toList());
                simpleApproveDescDto.setContractUrlList(collect1);
            }

            simpleApproveDescDtoList.add(simpleApproveDescDto);


        }
        return simpleApproveDescDtoList;
    }

    /**
     * 根据流程实例id 获取评论列表
     *
     * @param processInstanceId
     * @param processTenantId
     * @return
     */
    @Override
    public R<Map<String, List<SimpleApproveDescDto>>> queryProcessInstanceTaskComments(String processInstanceId, String processTenantId) {
        List<Comment> processInstanceComments = taskService.getProcessInstanceComments(processInstanceId);
        if(CollUtil.isEmpty(processInstanceComments)){

            return R.success(new HashMap<>());
        }
        Set<String> taskIdSet = processInstanceComments.stream().map(Comment::getTaskId).collect(Collectors.toSet());

        List<Attachment> processInstanceAttachments = taskService.getProcessInstanceAttachments(processInstanceId);


        Map<String,String> taskTenantIdMap=new HashMap<>();


        List<Task> taskList = taskService.createTaskQuery().taskIds(taskIdSet).list();
        for (Task task : taskList) {
            taskTenantIdMap.put(task.getId(),task.getTenantId());
        }
        List<HistoricVariableInstance> historicVariableInstanceList = historyService.createHistoricVariableInstanceQuery().taskIds(taskIdSet).list();
        for (HistoricVariableInstance historicVariableInstance : historicVariableInstanceList) {
            if(StrUtil.equals(historicVariableInstance.getVariableName(),FlyFlowConstant.VariableKey.TASK_TENANT_ID)){
                taskTenantIdMap.put(historicVariableInstance.getTaskId(),Convert.toStr(historicVariableInstance.getValue()));
            }
        }

        Map<String, List<SimpleApproveDescDto>> map = new HashMap<>();
        for (String s : taskIdSet) {

            List<Comment> taskComments = new ArrayList<>();
            List<Attachment> taskAttachments = processInstanceAttachments.stream().filter(w -> StrUtil.equals(s, w.getTaskId())).collect(Collectors.toList());


            for (String type : IBaseEnum.getAllValueList(ApproveDescTypeEnum.class)) {
                List<Comment> approveDescList = processInstanceComments.stream()
                        .filter(w -> StrUtil.equals(s, w.getTaskId()))
                        .filter(w -> StrUtil.equals(type, w.getType()))
                        .collect(Collectors.toList());

                taskComments.addAll(approveDescList);
            }


            List<SimpleApproveDescDto> simpleApproveDescDtoList = getApproveDescDtoList(taskComments, taskAttachments, MapUtil.getStr(taskTenantIdMap,s,TenantUtil.get()));

            map.put(s, simpleApproveDescDtoList);

        }

        return R.success(map);
    }

    /**
     * 查询投票节点投票结果
     *
     * @param voteResultParamDto
     * @return
     */
    @Override
    public R<PageResultDto<Map<String,Object>>> queryProcessInstanceVoteNodeResult(VoteResultParamDto voteResultParamDto) {

        String processInstanceId = voteResultParamDto.getProcessInstanceId();
        Integer pageNum = voteResultParamDto.getPageNum();
        Integer pageSize = voteResultParamDto.getPageSize();
        boolean completed = voteResultParamDto.isCompleted();
        List<String> executionIdList = voteResultParamDto.getExecutionIdList();

        //已结束的任务
        List<HistoricTaskInstance> historicTaskInstanceList =
                historyService.createHistoricTaskInstanceQuery().processInstanceId(processInstanceId).list();

        //匹配的结束的任务
        List<HistoricTaskInstance> matchHistoryTaskList =
                historicTaskInstanceList.stream().filter(w -> executionIdList.contains(w.getExecutionId())).collect(Collectors.toList());


        PageResultDto<Map<String,Object>> pageResultDto=new PageResultDto<>();


        //总人数
        pageResultDto.setTotal(Long.valueOf(matchHistoryTaskList.size()));

        List<Map<String,Object>> list=new ArrayList();




        for (HistoricTaskInstance task : matchHistoryTaskList) {


            Map userMap=new HashMap();



            List<HistoricVariableInstance> list1 = historyService.createHistoricVariableInstanceQuery().executionId(task.getExecutionId()).list();

            Map<String, Object> taskLocalVariables = new HashMap<>();
            for (HistoricVariableInstance historicVariableInstance : list1) {
                taskLocalVariables.put(historicVariableInstance.getVariableName(),historicVariableInstance.getValue());
            }
//                投票人
            String assignee = task.getAssignee();
            userMap.put("userId",assignee);
            userMap.put("status","processing");
            userMap.put("endTime",task.getEndTime());

            if(task.getEndTime()!=null){
                String taskType = MapUtil.getStr(taskLocalVariables, TASK_TYPE);
                if(StrUtil.equals(taskType,TaskTypeEnum.ABSTAIN_VOTE.getValue())){
                    userMap.put("status","abstain");

                }
                if(StrUtil.equals(taskType,TaskTypeEnum.VOTE.getValue())){
                    userMap.put("status","completed");

                    //投票值
                    Map<String, Object> voteValue = MapUtil.get(taskLocalVariables, VOTE_TASK_VARIABLES,
                            new TypeReference<Map<String, Object>>() {
                            });

                    userMap.put("voteValue",voteValue);

                }
            }


            list.add(userMap);
        }




        pageResultDto.setRecords(list);

        return R.success(pageResultDto);
    }

    /**
     * 查询流程实例评论
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R queryProcessInstanceComments(String processInstanceId) {
        List<Comment> taskComments = taskService.getProcessInstanceComments(processInstanceId);


        List<Attachment> taskAttachments = taskService.getProcessInstanceAttachments(processInstanceId);


        List<SimpleApproveDescDto> simpleApproveDescDtoList = new ArrayList<>();


        for (Comment comment : taskComments) {
            String id = comment.getId();
            Date time = comment.getTime();
            String fullMessage = comment.getFullMessage();
            TaskCommentDto taskCommentDto = JsonUtil.parseObject(fullMessage, TaskCommentDto.class);


            String userId = taskCommentDto.getUserId();
            Boolean isSys = taskCommentDto.getSys();


            SimpleApproveDescDto simpleApproveDescDto = new SimpleApproveDescDto();
            simpleApproveDescDto.setDate(time);
            simpleApproveDescDto.setMsgId(id);
            simpleApproveDescDto.setSys(isSys);
            simpleApproveDescDto.setUserId(userId);
            simpleApproveDescDto.setType(comment.getType());
            simpleApproveDescDto.setMessage(fullMessage);


            //图片文件
            {
                List<Attachment> collect = taskAttachments.stream()
                        .filter(w -> StrUtil.equals(w.getDescription(), id))
                        .filter(w -> StrUtil.equals(w.getType(), ApproveAttachmentTypeEnum.IMAGE.getValue()))
                        .collect(Collectors.toList());
                List<UploadValue> approveImageList = new ArrayList<>();
                for (Attachment attachment : collect) {
                    UploadValue uploadValue = new UploadValue();
                    uploadValue.setUrl(attachment.getUrl());
                    uploadValue.setName(attachment.getName());
                    approveImageList.add(uploadValue);
                }
                simpleApproveDescDto.setApproveImageList(approveImageList);
            }

            {
                List<Attachment> collect = taskAttachments.stream()
                        .filter(w -> StrUtil.equals(w.getDescription(), id))
                        .filter(w -> StrUtil.equals(w.getType(), ApproveAttachmentTypeEnum.FILE.getValue()))
                        .collect(Collectors.toList());
                List<UploadValue> approveImageList = new ArrayList<>();
                for (Attachment attachment : collect) {
                    UploadValue uploadValue = new UploadValue();
                    uploadValue.setUrl(attachment.getUrl());
                    uploadValue.setName(attachment.getName());
                    approveImageList.add(uploadValue);
                }
                simpleApproveDescDto.setApproveFileList(approveImageList);
            }

            simpleApproveDescDtoList.add(simpleApproveDescDto);


        }

        return R.success(simpleApproveDescDtoList);

    }

    /**
     * 查询任务变量
     *
     * @param paramDto
     * @return
     */
    @Override
    public R queryTaskVariables(VariableQueryParamDto paramDto) {


        List<String> keyList = paramDto.getKeyList();
        if (CollUtil.isEmpty(keyList)) {
            TaskQuery taskQuery = taskService.createTaskQuery().taskTenantId(TenantUtil.get());

            Task task = taskQuery.taskId(paramDto.getTaskId()).singleResult();
            if (task == null) {
                return R.fail("任务不存在");
            }

            Map<String, Object> variables = runtimeService.getVariables(task.getExecutionId());

            return R.success(variables);
        }

        Map<String, Object> variables = taskService.getVariables(paramDto.getTaskId(), keyList);
        return R.success(variables);
    }

    /**
     * 提交评论
     *
     * @param taskParamDto
     * @return
     */
    @Transactional
    @Override
    public R submitComment(TaskParamDto taskParamDto) {


        Task task = taskService.createTaskQuery().taskTenantId(TenantUtil.get()).taskId(taskParamDto.getTaskId()).singleResult();

        if (task == null) {
            return R.fail("任务不存在");
        }
        Comment comment = saveUserCommentToTask(ApproveDescTypeEnum.COMMENT.getValue(), taskParamDto.getApproveDesc(), taskParamDto.getUserId(),
                "添加了评论", taskParamDto.getTaskId(), taskParamDto.getProcessInstanceId());

        //保存图片和文件
        saveAttachment(taskParamDto, comment.getId(), taskParamDto.getTaskId(), taskParamDto.getProcessInstanceId());

        return R.success();
    }

    /**
     * 管理员设置执行人--转交
     *
     * @param adminHandOverDto
     * @return
     */
    @Override
    public R setAssigneeByAdmin(AdminHandOverDto adminHandOverDto) {
        String processInstanceId = adminHandOverDto.getProcessInstanceId();

        long count = runtimeService.createProcessInstanceQuery().processInstanceTenantId(TenantUtil.get()).processInstanceId(processInstanceId).count();
        if (count < 1) {
            return R.fail("流程实例不存在");
        }


        NodeUser user = adminHandOverDto.getUser();

        List<TaskDto> taskDtoList = adminHandOverDto.getTaskDtoList();

        if (user == null) {
            return R.fail("请选择任务执行人");
        }

        if (CollUtil.isEmpty(taskDtoList)) {
            return R.fail("请选择要转交的任务");
        }

        List<Task> existList = taskService.createTaskQuery().taskTenantId(TenantUtil.get()).processInstanceId(processInstanceId).list();


        for (TaskDto taskDto : taskDtoList) {
            String assign = taskDto.getAssign();
            if (StrUtil.equals(assign, user.getId())) {
                continue;
            }
            String nodeId = taskDto.getNodeId();

            Task task = existList.stream()
                    .filter(w -> StrUtil.equals(w.getAssignee(), user.getId()))
                    .filter(w -> StrUtil.equals(w.getTaskDefinitionKey(), nodeId)).findAny().orElse(null);
            if (task != null) {
                taskService.setVariableLocal(taskDto.getTaskId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                        TaskTypeEnum.BACK_JOIN_ADMIN.getValue()
                );
                {
                    saveSysCommentToTask(ApproveDescTypeEnum.BACK_JOIN_ADMIN.getValue(), StrUtil.format("用户[{}]已经有该任务，删除用户[{}]的任务",
                            user.getName(),
                            taskDto.getUserName()

                    ), adminHandOverDto.getCurrentUserName(), taskDto.getTaskId(), processInstanceId);


                }


                //如果接收人已经在这个节点有任务了 则直接删除旧的任务
                runtimeService.deleteMultiInstanceExecution(taskDto.getExecutionId(), false);
            } else {

                taskService.setVariableLocal(taskDto.getTaskId(), FlyFlowConstant.VariableKey.TASK_TYPE,
                        TaskTypeEnum.BACK_JOIN_ADMIN.getValue()
                );
                {
                    saveSysCommentToTask(ApproveDescTypeEnum.BACK_JOIN_ADMIN.getValue(), StrUtil.format("将[{}]的任务将转交给:{}",
                            taskDto.getUserName(),
                            user.getName()
                    ), adminHandOverDto.getCurrentUserId(), taskDto.getTaskId(), processInstanceId);


                }


                taskService.setAssignee(taskDto.getTaskId(), user.getId());
            }
        }


        return R.success();
    }

    /**
     * 查询任务的执行人
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R<List<TaskDto>> queryTaskAssignee(QueryTaskAssigneeDto taskParamDto) {

        TaskQuery taskQuery = taskService.createTaskQuery();
        if (StrUtil.isNotBlank(taskParamDto.getNodeId())) {
            taskQuery = taskQuery.taskDefinitionKey(taskParamDto.getNodeId());
        }
        if (StrUtil.isNotBlank(taskParamDto.getExecutionId())) {
            taskQuery = taskQuery.executionId(taskParamDto.getExecutionId());
        }
        List<Task> list = taskQuery.processInstanceId(taskParamDto.getProcessInstanceId()).list();

        String parentExecutionId = taskParamDto.getParentExecutionId();

        List<String> executionIdList = null;
        //查询下级的执行id集合
        if (StrUtil.isNotBlank(parentExecutionId)) {
            executionIdList = ExecutionUtil.getChildExecutionIdList(parentExecutionId,
                    taskParamDto.getProcessInstanceId(),TenantUtil.get());
            if (CollUtil.isEmpty(executionIdList)) {
                return R.success(new ArrayList<>());
            }
        }

        List<TaskDto> taskDtoList = new ArrayList<>();

        //是否包含空执行人的任务
        Boolean containEmptyAssignee = taskParamDto.getContainEmptyAssignee();

        for (Task task : list) {

            if (CollUtil.isNotEmpty(executionIdList)) {
                if (!executionIdList.contains(task.getExecutionId())) {
                    continue;
                }
            }
            String assignee = task.getAssignee();
            if(!containEmptyAssignee){
                if(StrUtil.isBlank(assignee)){
                    continue;
                }
            }
            Map<String, Object> taskServiceVariables = taskService.getVariables(task.getId());

            //流程租户id
            String processTenantId = MapUtil.getStr(taskServiceVariables, FlyFlowConstant.VariableKey.PROCESS_TENANT_ID);


            TaskDto taskDto = new TaskDto();
            taskDto.setAssign(assignee);
            taskDto.setExecutionId(task.getExecutionId());
            taskDto.setTaskId(task.getId());
            taskDto.setTaskName(task.getName());
            taskDto.setNodeId(task.getTaskDefinitionKey());
            taskDto.setProcessInstanceId(task.getProcessInstanceId());
            taskDto.setTaskTenantId(task.getTenantId());
            taskDto.setProcessTenantId(processTenantId);

            String processDefinitionId = task.getProcessDefinitionId();
            //流程id
            String flowId = FlowableUtils.getFlowId(processDefinitionId, StrUtil.blankToDefault(processTenantId,task.getTenantId()));

            taskDto.setFlowId(flowId);
            taskDtoList.add(taskDto);
        }


        return R.success(taskDtoList);
    }
}

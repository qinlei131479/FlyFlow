package cc.flyflow.common.service.core;

import cc.flyflow.common.dto.*;
import cc.flyflow.common.dto.task.QueryTaskAssigneeDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.dto.vote.VoteResultParamDto;

import java.util.List;
import java.util.Map;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-10-16 16:59
 */
public interface ITaskService {
    /**
     * 完成任务
     *
     * @param taskParamDto
     * @return
     */
    R complete(TaskParamDto taskParamDto);

    /**
     * 办理任务
     * @param taskParamDto
     * @return
     */
    R completeHandleTask(TaskParamDto taskParamDto);

    /**
     * 投票任务
     * @param taskParamDto
     * @return
     */
    R completeVoteTask(TaskParamDto taskParamDto);

    /**
     * 发起投票任务--弃权
     * @param taskParamDto
     * @return
     */
    R abstainVoteTask(TaskParamDto taskParamDto);

    /**
     * 完成抢单任务
     * @param taskParamDto
     * @return
     */
    R completeClaimTask(TaskParamDto taskParamDto);

    /**
     * 抢单
     * @param taskParamDto
     * @return
     */
    R claimTask(TaskParamDto taskParamDto);

    /**
     * 退单
     * @param taskParamDto
     * @return
     */
    R unclaimTask(TaskParamDto taskParamDto);

    /**
     * 完成任务签署合同
     * @param taskParamDto
     * @return
     */
    R completeSignContractTask(TaskParamDto taskParamDto);

    /**
     * 查询签署合同的url
     * @param taskIdList
     * @return
     */
    R<Map<String, SignContractInfoDto>> queryTaskSignContractInfo(List<String> taskIdList);

    /**
     * 委派任务
     *
     * @param taskParamDto
     * @return
     */
    R delegateTask(TaskParamDto taskParamDto);

    /**
     * 加签任务完成
     *
     * @param taskParamDto
     * @return
     */
    R resolveTask(TaskParamDto taskParamDto);

    /**
     * 转交
     *
     * @param taskParamDto
     * @return
     */
    R setAssignee(TaskParamDto taskParamDto);

    /**
     * 删除执行人
     *
     * @param taskParamDto
     * @return
     */
    R delAssignee(TaskParamDto taskParamDto);

    /**
     * 添加执行人
     *
     * @param taskParamDto
     * @return
     */
    R addAssignee(TaskParamDto taskParamDto);

    /**
     * 驳回
     *
     * @param taskParamDto
     * @return
     */
    R reject(TaskParamDto taskParamDto);

    /**
     * 撤回
     *
     * @param taskParamDto
     * @return
     */
    R revoke(TaskParamDto taskParamDto);

    /**
     * 当前节点撤回
     * @param taskParamDto 撤回参数对象
     * @return
     */
    R revokeAtCurrentNode(TaskParamDto taskParamDto);

    /**
     * 查询任务
     *
     * @param taskId
     * @param userId
     * @param processTenantId
     * @return
     */
    R queryTask(String taskId, String userId, String processTenantId);

    /**
     * 根据执行id查询所有的任务id
     * @param executionId
     * @return
     */
    R<List<String>> queryTaskIdListByExecutionId(String executionId);
    /**
     * 查询任务评论
     *
     * @param paramDto
     * @return
     */
    R queryTaskComments(VariableQueryParamDto paramDto);

    /**
     * 根据流程实例id 获取评论列表
     *
     * @param processInstanceId
     * @param processTenantId
     * @return
     */
    R<Map<String, List<SimpleApproveDescDto>>> queryProcessInstanceTaskComments(String processInstanceId, String processTenantId);

    /**
     * 查询投票节点投票结果
     * @param voteResultParamDto
     * @return
     */
    R<PageResultDto<Map<String,Object>>> queryProcessInstanceVoteNodeResult(VoteResultParamDto voteResultParamDto);


    /**
     * 查询流程实例评论
     *
     * @param processInstanceId
     * @return
     */
    R queryProcessInstanceComments(String processInstanceId);

    /**
     * 查询任务变量
     *
     * @param paramDto
     * @return
     */
    R queryTaskVariables(VariableQueryParamDto paramDto);

    /**
     * 提交评论
     *
     * @param taskParamDto
     * @return
     */
    R submitComment(TaskParamDto taskParamDto);


    /**
     * 管理员设置执行人--转交
     * @param adminHandOverDto
     * @return
     */
    R setAssigneeByAdmin(AdminHandOverDto adminHandOverDto);

    /**
     * 查询任务的执行人
     * @param taskParamDto
     * @return
     */
    R<List<TaskDto>> queryTaskAssignee( QueryTaskAssigneeDto taskParamDto);
}

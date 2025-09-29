package cc.flyflow.inner.api.api.core;

import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.dto.task.QueryTaskAssigneeDto;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.dto.vote.VoteResultParamDto;

import java.util.List;
import java.util.Map;

/**
 * @className: TaskApi
 * @author: zhj
 * @date: 2025/9/25 15:55
 * @Version: 1.0
 * @description:
 */
public interface TaskApi {
    /**
     * 完成任务
     *
     * @param taskParamDto
     * @return
     */
    R<Object> complete(TaskParamDto taskParamDto);

    /**
     * 办理任务
     *
     * @param taskParamDto
     * @return
     */
    R<Object> completeHandleTask(TaskParamDto taskParamDto);

    /**
     * 投票任务
     *
     * @param taskParamDto
     * @return
     */
    R<Object> completeVoteTask(TaskParamDto taskParamDto);

    /**
     * 发起投票任务--弃权
     *
     * @param taskParamDto
     * @return
     */
    R<Object> abstainVoteTask(TaskParamDto taskParamDto);

    /**
     * 完成抢单任务
     *
     * @param taskParamDto
     * @return
     */
    R<Object> completeClaimTask(TaskParamDto taskParamDto);

    /**
     * 抢单
     *
     * @param taskParamDto
     * @return
     */
    R<Object> claimTask(TaskParamDto taskParamDto);

    /**
     * 退单
     *
     * @param taskParamDto
     * @return
     */
    R<Object> unclaimTask(TaskParamDto taskParamDto);

    /**
     * 完成任务签署合同
     *
     * @param taskParamDto
     * @return
     */
    R<Object> completeSignContractTask(TaskParamDto taskParamDto);

    /**
     * 查询签署合同的url
     *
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
    R<Object> delegateTask(TaskParamDto taskParamDto);

    /**
     * 加签任务完成
     *
     * @param taskParamDto
     * @return
     */
    R<Object> resolveTask(TaskParamDto taskParamDto);

    /**
     * 转交
     *
     * @param taskParamDto
     * @return
     */
    R<Object> setAssignee(TaskParamDto taskParamDto);

    /**
     * 删除执行人
     *
     * @param taskParamDto
     * @return
     */
    R<Object> delAssignee(TaskParamDto taskParamDto);

    /**
     * 添加执行人
     *
     * @param taskParamDto
     * @return
     */
    R<Object> addAssignee(TaskParamDto taskParamDto);

    /**
     * 驳回
     *
     * @param taskParamDto
     * @return
     */
    R<Object> reject(TaskParamDto taskParamDto);

    /**
     * 撤回
     *
     * @param taskParamDto
     * @return
     */
    R<Object> revoke(TaskParamDto taskParamDto);

    /**
     * 当前节点撤回
     *
     * @param taskParamDto 撤回参数对象
     * @return
     */
    R<Object> revokeAtCurrentNode(TaskParamDto taskParamDto);

    /**
     * 查询任务
     *
     * @param taskId
     * @param userId
     * @param processTenantId
     * @return
     */
    R<TaskResultDto> queryTask(String taskId, String userId, String processTenantId);

    /**
     * 根据执行id查询所有的任务id
     *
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
    R<List<SimpleApproveDescDto>> queryTaskComments(VariableQueryParamDto paramDto);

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
     *
     * @param voteResultParamDto
     * @return
     */
    R<PageResultDto<Map<String, Object>>> queryProcessInstanceVoteNodeResult(VoteResultParamDto voteResultParamDto);


    /**
     * 查询任务变量
     *
     * @param paramDto
     * @return
     */
    R<Map<String, Object>> queryTaskVariables(VariableQueryParamDto paramDto);


    /**
     * 管理员设置执行人--转交
     *
     * @param adminHandOverDto
     * @return
     */
    R<Object> setAssigneeByAdmin(AdminHandOverDto adminHandOverDto);

    /**
     * 查询任务的执行人
     *
     * @param taskParamDto
     * @return
     */
    R<List<TaskDto>> queryTaskAssignee(QueryTaskAssigneeDto taskParamDto);

}

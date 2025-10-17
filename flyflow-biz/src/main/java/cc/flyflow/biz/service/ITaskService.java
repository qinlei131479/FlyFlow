package cc.flyflow.biz.service;

import cc.flyflow.outer.api.dto.AdminCancelProcessInstanceParam;
import cc.flyflow.outer.api.dto.AdminHandOverDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TaskParamDto;

/**
 * 任务处理
 */
public interface ITaskService {


    /**
     * 完成任务
     *
     * @param taskParamDto
     * @return
     */
    R<Object> completeTask(TaskParamDto taskParamDto);

    /**
     * 拒绝任务
     *
     * @param taskParamDto
     * @return
     */
    R<Object> refuseTask(TaskParamDto taskParamDto);

    /**
     * 办理任务
     *
     * @param taskParamDto
     * @return
     */
    R<Object> completeHandleTask(TaskParamDto taskParamDto);

    /**
     * 完成抢单任务
     *
     * @param taskParamDto
     * @return
     */
    R<Object> completeClaimTask(TaskParamDto taskParamDto);

    /**
     * 完成投票任务
     *
     * @param taskParamDto
     * @return
     */
    R<Object> completeVoteTask(TaskParamDto taskParamDto);

    /**
     * 放弃投票任务--弃权
     *
     * @param taskParamDto
     * @return
     */
    R<Object> abstainVoteTask(TaskParamDto taskParamDto);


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
     * 前加签
     *
     * @param taskParamDto
     * @return
     */
    R<Object> delegateTask(TaskParamDto taskParamDto);

    /**
     * 加签完成任务
     *
     * @param taskParamDto
     * @return
     */
    R<Object> resolveTask(TaskParamDto taskParamDto);

    /**
     * 设置执行人
     *
     * @param taskParamDto
     * @return
     */
    R<Object> setAssignee(TaskParamDto taskParamDto);

    /**
     * 添加执行人
     *
     * @param taskParamDto
     * @return
     */
    R<Object> addAssignee(TaskParamDto taskParamDto);

    /**
     * 减少执行人
     *
     * @param taskParamDto
     * @return
     */
    R<Object> delAssignee(TaskParamDto taskParamDto);


    /**
     * 退回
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
     * 管理员设置执行人--转交
     *
     * @param adminHandOverDto
     * @return
     */
    R<Object> setAssigneeByAdmin(AdminHandOverDto adminHandOverDto);

    /**
     * 管理员撤销流程
     * @param adminCancelProcessInstanceParam
     * @return
     */
    R<Object> cancelProcessInstanceByAdmin(AdminCancelProcessInstanceParam adminCancelProcessInstanceParam);

    /**
     * 获取任务信息
     *
     * @param taskId 任务id
     * @return
     */
    R<Object> getTask(String taskId);

}

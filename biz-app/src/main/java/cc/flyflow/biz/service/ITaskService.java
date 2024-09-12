package cc.flyflow.biz.service;

import cc.flyflow.biz.vo.ContractImgVo;
import cc.flyflow.common.dto.AdminHandOverDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TaskParamDto;

/**
 * 任务处理
 */
public interface ITaskService {

    /**
     * 提交评论
     *
     * @param taskParamDto
     * @return
     */
    R submitComment(TaskParamDto taskParamDto);

    /**
     * 完成任务
     *
     * @param taskParamDto
     * @return
     */
    R completeTask(TaskParamDto taskParamDto);

    /**
     * 拒绝任务
     * @param taskParamDto
     * @return
     */
    R refuseTask(TaskParamDto taskParamDto);

    /**
     * 办理任务
     * @param taskParamDto
     * @return
     */
    R completeHandleTask(TaskParamDto taskParamDto);

    /**
     * 完成抢单任务
     * @param taskParamDto
     * @return
     */
    R completeClaimTask(TaskParamDto taskParamDto);

    /**
     * 完成投票任务
     * @param taskParamDto
     * @return
     */
    R completeVoteTask(TaskParamDto taskParamDto);

    /**
     * 放弃投票任务--弃权
     * @param taskParamDto
     * @return
     */
    R abstainVoteTask(TaskParamDto taskParamDto);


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
     * 完成签署合同任务
     * @param taskParamDto
     * @return
     */
    R completeSignContractTask(TaskParamDto taskParamDto);

    /**
     * 查询待签署的合同
     * @param taskId
     * @return
     */
    R querySignContractInfo(String taskId);

    /**
     * 查询合同图片
     * @param contractImgVo
     * @return
     */
    R queryContractImg(ContractImgVo contractImgVo);

    /**
     * 前加签
     *
     * @param taskParamDto
     * @return
     */
    R delegateTask(TaskParamDto taskParamDto);

    /**
     *  加签完成任务
     * @param taskParamDto
     * @return
     */
    R resolveTask(TaskParamDto taskParamDto);

    /**
     * 设置执行人
     *
     * @param taskParamDto
     * @return
     */
    R setAssignee(TaskParamDto taskParamDto);

    /**
     * 添加执行人
     * @param taskParamDto
     * @return
     */
    R addAssignee(TaskParamDto taskParamDto);

    /**
     * 减少执行人
     * @param taskParamDto
     * @return
     */
    R delAssignee(TaskParamDto taskParamDto);




    /**
     * 退回
     * @param taskParamDto
     * @return
     */
    R reject(TaskParamDto taskParamDto);

    /**
     * 撤回
     * @param taskParamDto
     * @return
     */
    R revoke(TaskParamDto taskParamDto);

    /**
     * 管理员设置执行人--转交
     * @param adminHandOverDto
     * @return
     */
    R setAssigneeByAdmin(AdminHandOverDto adminHandOverDto);

    /**
     * 获取任务信息
     * @param taskId 任务id
     * @return
     */
    R getTask(String taskId);

}

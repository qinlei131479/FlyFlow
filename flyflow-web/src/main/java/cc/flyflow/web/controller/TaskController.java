package cc.flyflow.web.controller;

import cc.flyflow.biz.service.ITaskService;
import cc.flyflow.common.config.ApiLogAnno;
import cc.flyflow.common.constants.ValidGroup;
import cc.flyflow.common.dto.AdminHandOverDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.SignContractInfoDto;
import cc.flyflow.common.dto.TaskParamDto;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 任务实例接口
 */

@Tag(name = "任务实例接口", description = "任务实例接口")
@RestController
@RequestMapping(value = "task")
public class TaskController {

    @Resource
    private ITaskService taskService;


    /**
     * 提交评论
     *
     * @param completeParamDto
     * @return
     */


    @Operation(summary = "提交评论", description = "提交评论")
    @SneakyThrows
    @PostMapping("submitComment")
    public R submitComment(@RequestBody TaskParamDto completeParamDto) {

        return taskService.submitComment(completeParamDto);

    }

    /**
     * 完成任务
     *
     * @param completeParamDto
     * @return
     */


    @Operation(summary = "完成任务", description = "完成任务")
    @SneakyThrows
    @PostMapping("completeTask")
    @ApiLogAnno(title = "提交任务",desc = "'完成审批'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    public R completeTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.completeTask(completeParamDto);

    }

    /**
     * 拒绝
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "提交任务",desc = "'拒绝审批'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @PostMapping("refuseTask")
    public R refuseTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.refuseTask(completeParamDto);

    }

    /**
     * 办理任务
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "办理任务",desc = "'完成办理'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @PostMapping("completeHandleTask")
    public R completeHandleTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.completeHandleTask(completeParamDto);

    }
    /**
     * 完成抢单任务
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "抢单任务",desc = "'完成抢单任务'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @PostMapping("completeClaimTask")
    public R completeClaimTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.completeClaimTask(completeParamDto);

    }
    /**
     * 完成投票任务
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "投票任务",desc = "'完成投票'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @PostMapping("completeVoteTask")
    public R completeVoteTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.completeVoteTask(completeParamDto);

    }

    /**
     * 投票弃权
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "投票任务",desc = "'弃权'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @PostMapping("abstainVoteTask")
    public R abstainVoteTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.abstainVoteTask(completeParamDto);

    }

    /**
     * 抢单
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "抢单任务",desc = "'抢单'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @PostMapping("claimTask")
    public R claimTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.claimTask(completeParamDto);

    }

    /**
     *  退单
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "抢单任务",desc = "'退单'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @PostMapping("unclaimTask")
    public R unclaimTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.unclaimTask(completeParamDto);

    }

    /**
     * 完成签署合同任务
     *
     * @param completeParamDto
     * @return
     */





    /**
     * 获取待签署的合同
     *
     * @param taskId
     * @return
     */

    @Operation(summary = "获取待签署的合同", description = "获取待签署的合同")
    @SneakyThrows
    @GetMapping("querySignContractInfo")
    public R<SignContractInfoDto> querySignContractInfo(String taskId) {

        return taskService.querySignContractInfo(taskId);

    }



    /**
     * 前加签
     *
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "人员变动",desc = "'委派'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @Operation(summary = "前加签", description = "前加签")
    @SneakyThrows
    @PostMapping("delegateTask")
    public R delegateTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.delegateTask(completeParamDto);

    }


    /**
     * 加签完成任务
     *
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "提交任务",desc = "'完成委派任务'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @Operation(summary = "加签完成任务", description = "加签完成任务")
    @SneakyThrows
    @PostMapping("resolveTask")
    public R resolveTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.resolveTask(completeParamDto);

    }

    /**
     * 设置执行人
     *
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "人员变动",desc = "'完成转交'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @Operation(summary = "设置执行人", description = "设置执行人")
    @SneakyThrows
    @PostMapping("setAssignee")
    public R setAssignee(@RequestBody TaskParamDto completeParamDto) {

        return taskService.setAssignee(completeParamDto);

    }

    /**
     * 加签
     *
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "人员变动",desc = "'完成加签'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @Operation(summary = "加签", description = "加签")
    @SneakyThrows
    @PostMapping("addAssignee")
    public R addAssignee(@RequestBody TaskParamDto completeParamDto) {

        return taskService.addAssignee(completeParamDto);

    }

    /**
     * 减签
     *
     * @param completeParamDto
     * @return
     */
    @ApiLogAnno(title = "人员变动",desc = "'完成减签'",processInstanceId = "#completeParamDto.processInstanceId",taskId =
            "#completeParamDto.taskId")
    @Operation(summary = "减签", description = "减签")
    @SneakyThrows
    @PostMapping("delAssignee")
    public R delAssignee(@RequestBody TaskParamDto completeParamDto) {

        return taskService.delAssignee(completeParamDto);

    }


    /**
     * 退回
     *
     * @param taskParamDto
     * @return
     */
    @ApiLogAnno(title = "任务变动",desc = "'驳回'",processInstanceId = "#taskParamDto.processInstanceId",taskId =
            "#taskParamDto.taskId")
    @Operation(summary = "退回", description = "退回")
    @PostMapping("reject")
    public R reject(@Validated(value= ValidGroup.HandleTask.Reject.class) @RequestBody TaskParamDto taskParamDto) {
        return taskService.reject(taskParamDto);
    }


    /**
     * 撤回
     *
     * @param taskParamDto
     * @return
     */
    @ApiLogAnno(title = "任务变动",desc = "'撤回'",processInstanceId = "#taskParamDto.processInstanceId",taskId =
            "#taskParamDto.taskId")
    @Operation(summary = "撤回", description = "撤回")
    @PostMapping("revoke")
    public R revoke(@RequestBody TaskParamDto taskParamDto) {
        return taskService.revoke(taskParamDto);
    }


    /**
     * 管理员设置执行人--转交
     *
     * @param adminHandOverDto
     * @return
     */
    @ApiLogAnno(title = "人员变动",desc = "'管理员转交'",processInstanceId = "#adminHandOverDto.processInstanceId")
    @SaCheckPermission({"admin:data:handover"})
    @Operation(summary = "管理员设置执行人--转交", description = "管理员设置执行人--转交")
    @PostMapping("setAssigneeByAdmin")
    public R setAssigneeByAdmin(@RequestBody AdminHandOverDto adminHandOverDto) {
        return taskService.setAssigneeByAdmin(adminHandOverDto);
    }

    /**
     * 获取任务信息
     *
     * @param taskId 任务id
     * @return
     */
    @Operation(summary = "获取任务信息", description = "获取任务信息")
    @GetMapping("getTask")
    public R getTask(String taskId) {
        return taskService.getTask(taskId);
    }

}

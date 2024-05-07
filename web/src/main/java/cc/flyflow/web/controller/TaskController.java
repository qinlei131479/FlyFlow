package cc.flyflow.web.controller;

import cc.flyflow.biz.service.ITaskService;
import cc.flyflow.biz.vo.ContractImgVo;
import cc.flyflow.common.config.NotWriteLogAnno;
import cc.flyflow.common.constants.ValidGroup;
import cc.flyflow.common.dto.AdminHandOverDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.SignContractInfoDto;
import cc.flyflow.common.dto.TaskParamDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 任务实例接口
 */
@Api(value = "task", tags = {"任务实例接口"})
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
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "completeParamDto", value = "", required = true)
    })
    @ApiOperation(value = "提交评论", notes = "提交评论", httpMethod = "POST")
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
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "completeParamDto", value = "", required = true)
    })
    @ApiOperation(value = "完成任务", notes = "完成任务", httpMethod = "POST")
    @SneakyThrows
    @PostMapping("completeTask")
    public R completeTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.completeTask(completeParamDto);

    }

    /**
     * 完成签署合同任务
     *
     * @param completeParamDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "completeParamDto", value = "", required = true)
    })
    @ApiOperation(value = "完成签署合同任务", notes = "完成签署合同任务", httpMethod = "POST")
    @SneakyThrows
    @PostMapping("completeSignContractTask")
    public R completeSignContractTask(@RequestBody TaskParamDto completeParamDto) {

        return taskService.completeSignContractTask(completeParamDto);

    }

    /**
     * 获取待签署的合同
     *
     * @param taskId
     * @return
     */
    @ApiOperation(value = "获取待签署的合同", notes = "获取待签署的合同", httpMethod = "GET")
    @SneakyThrows
    @GetMapping("querySignContractInfo")
    public R<SignContractInfoDto> querySignContractInfo(String taskId) {

        return taskService.querySignContractInfo(taskId);

    }

    /**
     * 查询合同图片
     *
     * @param contractImgVo
     * @return
     */
    @NotWriteLogAnno(exclude = false, all = false, printResultLog = false)
    @PostMapping("queryContractImg")
    public R queryContractImg(@RequestBody ContractImgVo contractImgVo) {
        return taskService.queryContractImg(contractImgVo);
    }

    /**
     * 前加签
     *
     * @param completeParamDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "completeParamDto", value = "", required = true)
    })
    @ApiOperation(value = "前加签", notes = "前加签", httpMethod = "POST")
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
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "completeParamDto", value = "", required = true)
    })
    @ApiOperation(value = "加签完成任务", notes = "加签完成任务", httpMethod = "POST")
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
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "completeParamDto", value = "", required = true)
    })
    @ApiOperation(value = "设置执行人", notes = "设置执行人", httpMethod = "POST")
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
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "completeParamDto", value = "", required = true)
    })
    @ApiOperation(value = "加签", notes = "加签", httpMethod = "POST")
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
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "completeParamDto", value = "", required = true)
    })
    @ApiOperation(value = "减签", notes = "减签", httpMethod = "POST")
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
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "taskParamDto", value = "", required = true)
    })
    @ApiOperation(value = "退回", notes = "退回", httpMethod = "POST")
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
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "taskParamDto", value = "", required = true)
    })
    @ApiOperation(value = "撤回", notes = "撤回", httpMethod = "POST")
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
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "AdminHandOverDto", name = "adminHandOverDto", value = "", required = true)
    })
    @ApiOperation(value = "管理员设置执行人--转交", notes = "管理员设置执行人--转交", httpMethod = "POST")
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
    @GetMapping("getTask")
    public R getTask(String taskId) {
        return taskService.getTask(taskId);
    }

}

package cc.flyflow.core.controller;

import cc.flyflow.common.dto.*;
import cc.flyflow.core.service.ITaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 任务控制器
 */
@Api(value = "task", tags = {"任务控制器"})
@RestController("taskControllerAtCore")
@Slf4j
@RequestMapping("core/task")
public class TaskController {

    @Autowired
    private ITaskService taskService;


    /**
     * 查询任务变量
     *
     * @param paramDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "VariableQueryParamDto", name = "paramDto", value = "", required = true)
    })
    @ApiOperation(value = "查询任务变量", notes = "查询任务变量", httpMethod = "POST")
    @PostMapping("queryTaskVariables")
    public R<Map<String, Object>> queryTaskVariables(@RequestBody VariableQueryParamDto paramDto) {
        return taskService.queryTaskVariables(paramDto);

    }

    /**
     * 查询任务评论
     *
     * @param paramDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "VariableQueryParamDto", name = "paramDto", value = "", required = true)
    })
    @ApiOperation(value = "查询任务评论", notes = "查询任务评论", httpMethod = "POST")
    @PostMapping("queryTaskComments")
    public R<List<SimpleApproveDescDto>> queryTaskComments(@RequestBody VariableQueryParamDto paramDto) {
        return taskService.queryTaskComments(paramDto);
    }

    /**
     * 查询流程实例评论
     *
     * @param processInstanceId
     * @return
     */
    @ApiOperation(value = "查询流程实例评论", notes = "查询流程实例评论", httpMethod = "GET")
    @GetMapping("queryProcessInstanceComments")
    public R<List<SimpleApproveDescDto>> queryProcessInstanceComments(String processInstanceId) {
        return taskService.queryProcessInstanceComments(processInstanceId);
    }

    /**
     * 查询任务
     *
     * @param taskId
     * @return
     */
    @ApiOperation(value = "查询任务", notes = "查询任务", httpMethod = "GET")
    @GetMapping("queryTask")
    public R<TaskResultDto> queryTask(String taskId, String userId) {
        return taskService.queryTask(taskId, userId);
    }


    /**
     * 提交评论
     *
     * @param taskParamDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "taskParamDto", value = "", required = true)
    })
    @ApiOperation(value = "提交评论", notes = "提交评论", httpMethod = "POST")
    @Transactional
    @PostMapping("/submitComment")
    public R submitComment(@RequestBody TaskParamDto taskParamDto) {
        return taskService.submitComment(taskParamDto);
    }

    /**
     * 完成任务
     *
     * @param taskParamDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "taskParamDto", value = "", required = true)
    })
    @ApiOperation(value = "完成任务", notes = "完成任务", httpMethod = "POST")
    @Transactional
    @PostMapping("/complete")
    public R complete(@RequestBody TaskParamDto taskParamDto) {
        return taskService.complete(taskParamDto);
    }

    /**
     * 完成合同签署任务
     *
     * @param taskParamDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "taskParamDto", value = "", required = true)
    })
    @ApiOperation(value = "完成合同签署任务", notes = "完成合同签署任务", httpMethod = "POST")
    @Transactional
    @PostMapping("/completeSignContractTask")
    public R completeSignContractTask(@RequestBody TaskParamDto taskParamDto) {
        return taskService.completeSignContractTask(taskParamDto);
    }

    /**
     * 查询签署合同的信息
     *
     * @param taskIdList
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "List<String>", name = "taskIdList", value = "", required = true)
    })
    @ApiOperation(value = "查询签署合同的信息", notes = "查询签署合同的信息", httpMethod = "POST")
    @PostMapping("queryTaskSignContractInfo")
    public R<Map<String, SignContractInfoDto>> queryTaskSignContractInfo(@RequestBody List<String> taskIdList) {
        return taskService.queryTaskSignContractInfo(taskIdList);
    }

    /**
     * 前加签
     *
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "taskParamDto", value = "", required = true)
    })
    @ApiOperation(value = "前加签", notes = "前加签", httpMethod = "POST")
    @PostMapping("delegateTask")
    public R delegateTask(@RequestBody TaskParamDto taskParamDto) {
        return taskService.delegateTask(taskParamDto);
    }

    /**
     * 加签任务完成
     *
     * @param taskParamDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "taskParamDto", value = "", required = true)
    })
    @ApiOperation(value = "加签任务完成", notes = "加签任务完成", httpMethod = "POST")
    @PostMapping("resolveTask")
    public R resolveTask(@RequestBody TaskParamDto taskParamDto) {
        return taskService.resolveTask(taskParamDto);
    }

    /**
     * 设置执行人 后加签
     *
     * @param taskParamDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "taskParamDto", value = "", required = true)
    })
    @ApiOperation(value = "设置执行人 后加签", notes = "设置执行人 后加签", httpMethod = "POST")
    @PostMapping("setAssignee")
    public R setAssignee(@RequestBody TaskParamDto taskParamDto) {
        return taskService.setAssignee(taskParamDto);
    }


    /**
     * 添加执行人
     *
     * @param taskParamDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "taskParamDto", value = "", required = true)
    })
    @ApiOperation(value = "添加执行人", notes = "添加执行人", httpMethod = "POST")
    @PostMapping("addAssignee")
    public R addAssignee(@RequestBody TaskParamDto taskParamDto) {
        return taskService.addAssignee(taskParamDto);
    }


    /**
     * 删除执行人
     *
     * @param taskParamDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "TaskParamDto", name = "taskParamDto", value = "", required = true)
    })
    @ApiOperation(value = "删除执行人", notes = "删除执行人", httpMethod = "POST")
    @PostMapping("delAssignee")
    public R delAssignee(@RequestBody TaskParamDto taskParamDto) {
        return taskService.delAssignee(taskParamDto);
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
    public R reject(@RequestBody TaskParamDto taskParamDto) {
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
     * 当前节点撤回
     * @param taskParamDto 撤回对象
     * @return
     */
    @PostMapping("revokeAtCurrentNode")
    public R revokeAtCurrentNode(@RequestBody TaskParamDto taskParamDto) {
        return taskService.revokeAtCurrentNode(taskParamDto);

    }


    /**
     * 管理员转交
     *
     * @param adminHandOverDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "AdminHandOverDto", name = "adminHandOverDto", value = "", required = true)
    })
    @ApiOperation(value = "管理员转交", notes = "管理员转交", httpMethod = "POST")
    @PostMapping("setAssigneeByAdmin")
    public R setAssigneeByAdmin(@RequestBody AdminHandOverDto adminHandOverDto) {
        return taskService.setAssigneeByAdmin(adminHandOverDto);

    }


}

package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IProcessInstanceService;
import cc.flyflow.biz.service.IProcessInstanceUserCopyService;
import cc.flyflow.biz.vo.ProcessDataQueryVO;
import cc.flyflow.biz.vo.ProcessInstanceCopyVo;
import cc.flyflow.biz.vo.ProcessInstanceRecordVO;
import cc.flyflow.biz.vo.node.NodeImageVO;
import cc.flyflow.inner.api.config.log.ApiLogAnno;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 流程实例接口
 */

@Tag(name = "流程实例接口", description = "流程实例接口")
@RestController
@RequestMapping("process-instance")
public class ProcessInstanceController {

    @Resource
    private IProcessInstanceService processInstanceService;

    @Resource
    private IProcessInstanceUserCopyService processInstanceUserCopyService;

    /**
     *   换新接收任务--异步触发器
     *
     * @param processNotifyReceiveTaskDto
     * @return
     */


    @Operation(summary = "消息通知事件", description = "消息通知事件")
    @PostMapping("notifyReceiveTask")
    public R<Object> notifyReceiveTask(@Validated @RequestBody ProcessNotifyReceiveTaskDto processNotifyReceiveTaskDto) {
        return processInstanceService.notifyReceiveTask(processNotifyReceiveTaskDto);
    }

    /**
     * 启动流程
     *
     * @param processInstanceParamDto
     * @return
     */


    @Operation(summary = "启动流程", description = "启动流程")
    @SneakyThrows
    @PostMapping("startProcessInstance")
    @ApiLogAnno(title = "发起流程", desc = "'发起了一个流程实例:'+#processInstanceParamDto.uniqueId", flowId =
            "#processInstanceParamDto" +
                    ".flowId", uniqueId =
            "#processInstanceParamDto" +
                    ".uniqueId")
    public R<Object> startProcessInstance(@RequestBody ProcessInstanceParamDto processInstanceParamDto) {
        return processInstanceService.startProcessInstance(processInstanceParamDto);
    }


    /**
     * 查询当前登录用户已办任务的流程实例
     *
     * @param pageDto
     * @return
     */


    @Operation(summary = "查询当前登录用户已办任务的流程实例", description = "查询当前登录用户已办任务的流程实例")
    @SneakyThrows
    @PostMapping("queryMineDoneProcessInstance")
    public R<PageResultDto<ProcessInstanceDto>> queryMineDoneProcessInstance(@RequestBody ProcessDataQueryVO pageDto) {

        return processInstanceService.queryMineDoneProcessInstance(pageDto);

    }


    /**
     * 发起的流程列表
     *
     * @param pageDto
     * @return
     */


    @Operation(summary = "发起的流程列表", description = "发起的流程列表")
    @PostMapping("queryList")
    public R<PageResultDto<ProcessInstanceRecordVO>> queryList(@RequestBody ProcessDataQueryVO pageDto) {
        return processInstanceService.queryList(pageDto);
    }

    /**
     * 查询流程实例详情
     *
     * @param processInstanceId
     * @return
     */

    @Operation(summary = "查询流程实例详情", description = "查询流程实例详情")
    @GetMapping("queryDetailByProcessInstanceId")
    public R<ProcessInstanceRecordVO> queryDetailByProcessInstanceId(String processInstanceId) {
        return processInstanceService.queryDetailByProcessInstanceId(processInstanceId);
    }


    /**
     * 查询抄送我的流程实例
     *
     * @param pageDto
     * @return
     */


    @Operation(summary = "查询抄送我的流程实例", description = "查询抄送我的流程实例")
    @SneakyThrows
    @PostMapping("queryMineCCProcessInstance")
    public R<PageResultDto<ProcessInstanceCopyVo>> queryMineCCProcessInstance(@RequestBody ProcessDataQueryVO pageDto) {
        return processInstanceUserCopyService.queryMineCCProcessInstance(pageDto);
    }

    /**
     * 显示流程图
     *
     * @param procInsId 流程实例id
     * @return
     */


    @Operation(summary = "显示流程图", description = "显示流程图")
    @SneakyThrows
    @GetMapping("showImg")
    public R<NodeImageVO> showImg(String procInsId) {
        return processInstanceService.showImg(procInsId);
    }


    /**
     * 导出流程详情
     *
     * @param processInstanceId 流程实例id
     * @return 文件url
     */


    @Parameter(name = "processInstanceId", description = "流程实例id", in = ParameterIn.PATH, required = true)
    @Operation(summary = "导出流程详情", description = "导出流程详情")
    @PostMapping("export/{processInstanceId}")
    public R<String> export(@PathVariable String processInstanceId) {
        return processInstanceService.export(processInstanceId);
    }

    /**
     * 批量导出
     *
     * @param processInstanceParamDto
     * @return
     */


    @Operation(summary = "批量导出", description = "批量导出")
    @PostMapping("exportBatch")
    public R<String> exportBatch(@RequestBody ProcessInstanceParamDto processInstanceParamDto) {
        return processInstanceService.exportBatch(processInstanceParamDto);
    }

    /**
     * 结束流程
     *
     * @param processInstanceId
     * @return
     */


    @Parameter(name = "processInstanceId", description = "", in = ParameterIn.PATH, required = true)
    @Operation(summary = "结束流程", description = "结束流程")
    @SneakyThrows
    @PostMapping("stopProcessInstance/{processInstanceId}")
    public R<Object> stopProcessInstance(@PathVariable String processInstanceId) {

        return processInstanceService.stopProcessInstance(processInstanceId);

    }

    /**
     * 催办
     *
     * @param completeParamDto
     * @return
     */


    @Operation(summary = "催办", description = "催办")
    @SneakyThrows
    @PostMapping("urgeProcessInstance")
    public R<Object> urgeProcessInstance(@RequestBody TaskParamDto completeParamDto) {

        return processInstanceService.urgeProcessInstance(completeParamDto);

    }


    /**
     * 查询进行中的任务
     *
     * @param processInstanceId
     * @return
     */


    @Parameter(name = "processInstanceId", description = "", in = ParameterIn.PATH, required = true)
    @Operation(summary = "查询进行中的任务", description = "查询进行中的任务")
    @SneakyThrows
    @PostMapping("queryTaskListInProgress/{processInstanceId}")
    public R<List<TaskDto>> queryTaskListInProgress(@PathVariable String processInstanceId) {

        return processInstanceService.queryTaskListInProgress(processInstanceId);

    }


    /**
     * 查询流程实例变量
     *
     * @param processInstanceId
     * @return
     */
    @SaCheckPermission({"admin:data:editform"})
    @GetMapping("queryFormValue")
    public R<List<FormItemVO>> queryFormValue(String processInstanceId) {
        return processInstanceService.queryFormValue(processInstanceId);
    }

    /**
     * 修改流程变量
     *
     * @param taskParamDto
     * @return
     */
    @SaCheckPermission({"admin:data:editform"})
    @PostMapping("editFormValue")
    public R<Object> editFormValue(@RequestBody TaskParamDto taskParamDto) {
        return processInstanceService.editFormValue(taskParamDto);
    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     * @return
     */
    @PutMapping("suspend/{processInstanceId}")
    public R<Object> suspend(@PathVariable String processInstanceId) {
        return processInstanceService.suspend(processInstanceId);
    }

    /**
     * 激活挂起的流程实例
     *
     * @param processInstanceId
     * @return
     */
    @PutMapping("active/{processInstanceId}")
    public R<Object> active(@PathVariable String processInstanceId) {
        return processInstanceService.active(processInstanceId);

    }

}

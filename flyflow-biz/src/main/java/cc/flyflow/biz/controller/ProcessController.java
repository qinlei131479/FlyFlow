package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IProcessService;
import cc.flyflow.biz.vo.ProcessVO;
import cc.flyflow.inner.api.annos.WebRequestDecrypt;
import cc.flyflow.inner.api.annos.WebResponseEncrypt;
import cc.flyflow.inner.api.config.log.ApiLogAnno;
import cc.flyflow.outer.api.constants.ValidGroup;
import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 流程接口
 * @author xiaoge
 */

@Tag(name = "流程接口", description = "流程接口")
@Validated
@RestController
@RequestMapping(value = "process")
public class ProcessController {

    @Resource
    private IProcessService processService;

    /**
     * 根据流程唯一标识查询流程列表
     *
     * @param uniqueId
     * @return
     */


    @SaCheckPermission({"flowmain:manage"})
    @Parameter(name = "uniqueId", description = "", in = ParameterIn.PATH, required = true)
    @Operation(summary = "根据流程唯一标识查询流程列表", description = "根据流程唯一标识查询流程列表")
    @PostMapping("/getListByUniqueId/{uniqueId}")
    public R<PageResultDto<ProcessVO>> getListByUniqueId(@PathVariable String uniqueId, @RequestBody PageQueryDto pageQueryDto) {
        return processService.getListByUniqueId(uniqueId, pageQueryDto);
    }

    /**
     * 设置主流程
     *
     * @param flowId
     * @return
     */


    @Parameter(name = "flowId", description = "", in = ParameterIn.PATH, required = true)
    @Operation(summary = "设置主流程", description = "设置主流程")
    @PostMapping("setMainProcess/{flowId}")
    @ApiLogAnno(title = "流程管理", desc = "'设置主流程:'+#flowId", flowId = "#flowId")
    public R<Object> setMainProcess(@PathVariable String flowId) {
        return processService.setMainProcess(flowId);
    }

    /**
     * 获取详细数据
     *
     * @param flowId 流程id
     * @return
     */

    @Operation(summary = "获取详细数据", description = "获取详细数据")
    @GetMapping("getDetail")
    @WebResponseEncrypt
    public R<ProcessVO> getDetail(String flowId) {
        return processService.getDetail(flowId);
    }

    /**
     * 创建流程
     *
     * @param processVO
     * @return
     */


    @SaCheckPermission({"flow:edit"})
    @Operation(summary = "创建流程", description = "创建流程")
    @PostMapping("create")
    @WebRequestDecrypt
    @ApiLogAnno(title = "流程管理", desc = "'创建/修改流程:'+#processVO.flowId", flowId = "#processVO.flowId", uniqueId = "#processVO.uniqueId")
    public R<Object> create(@Validated(value = ValidGroup.Crud.Create.class) @RequestBody ProcessVO processVO) {
        return processService.create(processVO);
    }


    /**
     * 停用流程
     *
     * @param flowId
     * @return
     */
    @SaCheckPermission({"flow:stop"})
    @PutMapping("stop/{flowId}")
    @ApiLogAnno(title = "流程管理", desc = "'停用流程:'+#flowId", flowId = "#flowId")
    public R<Object> stop(@PathVariable String flowId) {
        return processService.update(flowId, "stop", null);
    }


    /**
     * 启用流程
     *
     * @param flowId
     * @return
     */
    @SaCheckPermission({"flow:restart"})
    @PutMapping("restart/{flowId}")
    @ApiLogAnno(title = "流程管理", desc = "'启用流程:'+#flowId", flowId = "#flowId")
    public R<Object> restart(@PathVariable String flowId) {
        return processService.update(flowId, "using", null);
    }


}

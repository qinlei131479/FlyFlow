package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IReportService;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 报表的控制器接口
 */

@Tag(name = "报表的控制器接口", description = "报表的控制器接口")
@RestController
@RequestMapping(value = "report")
public class ReportController {

    @Resource
    private IReportService reportService;

    /**
     * 查询数据列表
     *
     * @param param
     * @return
     */
    @SaCheckPermission({"flow:report"})
    @Operation(summary = "查询数据列表", description = "查询数据列表")
    @PostMapping("queryDataList")
    public R<PageResultDto<Map<String, Object>>> queryDataList(@RequestBody Map<String,Object> param) {
        return reportService.queryDataList(param);
    }

    /**
     * 导出数据列表
     *
     * @param param
     * @return
     */
    @SaCheckPermission({"flow:report"})
    @Operation(summary = "导出数据列表", description = "导出数据列表")
    @PostMapping("exportDataList")
    public R<String> exportDataList(@RequestBody Map<String,Object> param) {
        return reportService.exportDataList(param);
    }

    /**
     * 查询表头
     *
     * @param flowId 流程id
     * @return
     */
    @SaCheckPermission({"flow:report"})
    @Operation(summary = "查询表头", description = "查询表头")
    @GetMapping("queryHeaderList")
    public R<Object> queryHeaderList(String flowId) {
        return reportService.queryHeaderList(flowId);
    }

    /**
     * 查询可以显示的查询条件
     *
     * @param flowId 流程id
     * @return
     */

    @SaCheckPermission({"flow:report"})
    @Operation(summary = "查询可以显示的查询条件", description = "查询可以显示的查询条件")
    @GetMapping("queryConditionList")
    public R<Object> queryConditionList(String flowId) {
        return reportService.queryConditionList(flowId);
    }
}

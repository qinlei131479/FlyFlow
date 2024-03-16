package cc.flyflow.biz.controller;

import cc.flyflow.biz.service.IReportService;
import cc.flyflow.common.dto.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 报表的控制器接口
 */
@Api(value = "report", tags = {"报表的控制器接口"})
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
    @ApiOperation(value = "查询数据列表", notes = "查询数据列表", httpMethod = "POST")
    @PostMapping("queryDataList")
    public R queryDataList(@RequestBody Map param) {
        return reportService.queryDataList(param);
    }

    /**
     * 导出数据列表
     *
     * @param param
     * @return
     */
    @PostMapping("exportDataList")
    public R exportDataList(@RequestBody Map param) {
        return reportService.exportDataList(param);
    }

    /**
     * 查询表头
     *
     * @param flowId 流程id
     * @return
     */
    @ApiOperation(value = "查询表头", notes = "查询表头", httpMethod = "GET")
    @GetMapping("queryHeaderList")
    public R queryHeaderList(String flowId) {
        return reportService.queryHeaderList(flowId);
    }

    /**
     * 查询可以显示的查询条件
     *
     * @param flowId 流程id
     * @return
     */
    @ApiOperation(value = "查询可以显示的查询条件", notes = "查询可以显示的查询条件", httpMethod = "GET")
    @GetMapping("queryConditionList")
    public R queryConditionList(String flowId) {
        return reportService.queryConditionList(flowId);
    }
}

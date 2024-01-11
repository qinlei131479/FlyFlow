package com.cxygzl.biz.controller;

import com.cxygzl.biz.constants.ValidGroup;
import com.cxygzl.biz.service.IProcessService;
import com.cxygzl.biz.vo.ProcessDataQueryVO;
import com.cxygzl.biz.vo.ProcessVO;
import com.cxygzl.common.dto.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 流程接口
 */
@Api(value = "process", tags = {"流程接口"})
@Validated
@RestController
@RequestMapping(value = "process")
public class ProcessController {

    @Resource
    private IProcessService processService;
    /**
     * 根据流程唯一标识查询流程列表
     * @param uniqueId
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "path", dataType = "string", name = "uniqueId", value = "", required = true)
    })
    @ApiOperation(value = "根据流程唯一标识查询流程列表", notes = "根据流程唯一标识查询流程列表", httpMethod = "GET")
    @GetMapping("/getListByUniqueId/{uniqueId}")
    public R<ProcessVO> getListByUniqueId(@PathVariable String uniqueId){
        return processService.getListByUniqueId(uniqueId);
    }

    /**
     * 设置主流程
     * @param flowId
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "path", dataType = "string", name = "flowId", value = "", required = true)
    })
    @ApiOperation(value = "设置主流程", notes = "设置主流程", httpMethod = "POST")
    @PostMapping("setMainProcess/{flowId}")
    public R setMainProcess(@PathVariable String flowId){
        return processService.setMainProcess(flowId);
    }
    /**
     * 获取详细数据
     *
     * @param flowId 流程id
     * @param handleForm 处理表单数据
     * @return
     */
    @ApiOperation(value = "获取详细数据", notes = "获取详细数据", httpMethod = "GET")
    @GetMapping("getDetail")
    public R<ProcessVO> getDetail(String flowId,boolean handleForm) {
        return processService.getDetail(flowId,handleForm );
    }

    /**
     * 创建流程
     *
     * @param processVO
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "ProcessVO", name = "processVO", value = "", required = true)
    })
    @ApiOperation(value = "创建流程", notes = "创建流程", httpMethod = "POST")
    @PostMapping("create")
    public R create(@Validated(value= ValidGroup.Crud.Create.class) @RequestBody ProcessVO processVO) {
        return processService.create(processVO);
    }



    /**
     * 编辑表单
     *
     * @param flowId 摸板ID
     * @param type       类型 stop using delete
     * @param groupId 流程组id
     * @return 操作结果
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "path", dataType = "string", name = "flowId", value = "摸板ID", required = true),
            @ApiImplicitParam(paramType = "query", dataType = "string", name = "type", value = "类型 stop using delete", required = true),
            @ApiImplicitParam(paramType = "query", dataType = "long", name = "groupId", value = "流程组id")
    })
    @ApiOperation(value = "编辑表单", notes = "编辑表单", httpMethod = "PUT")
    @PutMapping("update/{flowId}")
   public R update(@PathVariable String flowId,
                 @RequestParam String type,
                 @RequestParam(required = false) Long groupId){
        return processService.update(flowId, type, groupId);
    }
    /**
     * 查询数据报表
     * @param param
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "ProcessDataQueryVO", name = "pageDto", value = "", required = true)
    })
    @ApiOperation(value = "查询数据报表", notes = "查询数据报表", httpMethod = "POST")
    @PostMapping("queryDataList")
    public R queryDataList(@RequestBody Map param){
        return processService.queryDataList(param);
    }
    /**
     * 导出数据报表
     * @param pageDto
     * @return 文件url
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "ProcessDataQueryVO", name = "pageDto", value = "", required = true)
    })
    @ApiOperation(value = "导出数据报表", notes = "导出数据报表", httpMethod = "POST")
    @PostMapping("exportDataList")
    public R<String> exportDataList(@RequestBody ProcessDataQueryVO pageDto){
        return processService.exportDataList(pageDto);
    }

}

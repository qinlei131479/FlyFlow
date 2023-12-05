package com.cxygzl.biz.controller;

import com.cxygzl.biz.service.IBaseService;
import com.cxygzl.biz.vo.NodeFormatParamVo;
import com.cxygzl.biz.vo.QueryFormListParamVo;
import com.cxygzl.biz.vo.WebVersionVO;
import com.cxygzl.common.dto.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping(value = {"base", "api/base"})
@Api(value = "基础接口控制器")
public class BaseController {

    @Resource
    private IBaseService baseService;

    /**
     * 修改前端版本号
     *
     * @param webVersionVO
     * @return
     */
    @ApiOperation(value = "设置前端版本号", notes = "根据版本号拦截请求，防止旧的接口请求导致数据错误")
    @ApiImplicitParam(name = "webVersionVO", required = true, dataType = "WebVersionVO")
    @PostMapping("setWebVersion")
    public R setWebVersion(@RequestBody WebVersionVO webVersionVO) {
        return baseService.setWebVersion(webVersionVO);
    }

    /**
     * 获取当前系统版本号
     *
     * @return
     */
    @GetMapping("getWebVersion")
    public R getWebVersion() {
        return baseService.getWebVersion();
    }


    /**
     * 首页数据
     *
     * @return
     */
    @GetMapping("index")
    public R index() {
        return baseService.index();
    }


    /**
     * 获取所有地区数据
     *
     * @return
     */
    @GetMapping("areaList")
    public R areaList() {
        return baseService.areaList();
    }

    /**
     * 同步数据
     *
     * @return
     */
    @PostMapping("loadRemoteData")
    public R loadRemoteData() {
        return baseService.loadRemoteData();
    }

    /**
     * 格式化流程显示
     *
     * @param nodeFormatParamVo
     * @return
     */
    @PostMapping("formatStartNodeShow")
    public R formatStartNodeShow(@RequestBody NodeFormatParamVo nodeFormatParamVo) {
        return baseService.formatStartNodeShow(nodeFormatParamVo);
    }

    /**
     * 查询头部显示数据
     *
     * @param nodeFormatParamVo
     * @return
     */
    @PostMapping("queryHeaderShow")
    public R queryHeaderShow(@RequestBody QueryFormListParamVo nodeFormatParamVo) {
        return baseService.queryHeaderShow(nodeFormatParamVo);
    }

    /**
     * 获取任务操作列表
     *
     * @param taskId
     * @return
     */
    @GetMapping("queryTaskOperData")
    public R queryTaskOperData(String taskId) {
        return baseService.queryTaskOperData(taskId);
    }

    /**
     * 查询打印数据
     *
     * @param processInstanceId
     * @return
     */
    @GetMapping("queryPrintData")
    public R queryPrintData(String processInstanceId) {
        return baseService.queryPrintData(processInstanceId);
    }

    /**
     * 获取用户默认的所有签署合同的印章url
     *
     * @return
     */
    @GetMapping("getUserSignContractUrl")
    public R<List<String>> getUserSignContractUrl() {
        return baseService.getUserSignContractUrl();
    }
}

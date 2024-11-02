package cc.flyflow.web.controller;

import cc.flyflow.biz.service.IBaseService;
import cc.flyflow.biz.vo.*;
import cc.flyflow.common.dto.IndexPageStatistics;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.vote.VoteResultParamDto;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import jakarta.validation.constraints.NotBlank;

/**
 * 基础的控制器接口
 */

@Tag(name = "基础的控制器接口", description = "基础的控制器接口")
@RestController
@Validated
@RequestMapping(value = "base")
public class BaseController {

    @Resource
    private IBaseService baseService;

    /**
     * 修改前端版本号
     *
     * @param webVersionVO
     * @return
     */


    @Operation(summary = "修改前端版本号", description = "修改前端版本号")
    @PostMapping("setWebVersion")
    public R setWebVersion(@RequestBody WebVersionVO webVersionVO) {
        return baseService.setWebVersion(webVersionVO);
    }

    /**
     * 获取当前系统版本号
     *
     * @return
     */

    @Operation(summary = "获取当前系统版本号", description = "获取当前系统版本号")
    @GetMapping("getWebVersion")
    public R getWebVersion() {
        return baseService.getWebVersion();
    }


    /**
     * 首页数据
     *
     * @return
     */

    @Operation(summary = "首页数据", description = "首页数据")
    @GetMapping("index")
    public R<IndexPageStatistics> index() {
        return baseService.index();
    }


    /**
     * 获取所有地区数据
     *
     * @return
     */

    @Operation(summary = "获取所有地区数据", description = "获取所有地区数据")
    @GetMapping("areaList")
    public R areaList() {
        return baseService.areaList();
    }

    /**
     * 同步数据--主要是真的第三方接口，比如钉钉
     *
     * @return
     */

    @Operation(summary = "同步数据--主要是真的第三方接口，比如钉钉", description = "同步数据--主要是真的第三方接口，比如钉钉")
    @SaCheckPermission({"sys:remote:sync"})
    @PostMapping("loadRemoteData")
    public R loadRemoteData() {
        return baseService.loadRemoteData();
    }

    /**
     * 同步远程的用户数据
     * @return
     */
    @SaCheckPermission({"sys:user:sync"})
    @Operation(summary = "同步远程的用户数据", description = "同步远程的用户数据")
    @PostMapping("loadRemoteUser")
    public R loadRemoteUser(String phone) {
        return baseService.loadRemoteUser(phone);
    }

    /**
     * 同步远程的部门数据
     * @return
     */
    @Operation(summary = "同步远程的部门数据", description = "同步远程的部门数据")
    @PostMapping("loadRemoteDept")
    @SaCheckPermission({"sys:dept:sync"})
    public R loadRemoteDept() {
        return baseService.loadRemoteDept();
    }

    /**
     * 格式化流程显示
     *
     * @param nodeFormatParamVo
     * @return
     */


    @Operation(summary = "格式化流程显示", description = "格式化流程显示")
    @PostMapping("formatStartNodeShow")
    public R<NodeFormatResultVo> formatStartNodeShow(@RequestBody NodeFormatParamVo nodeFormatParamVo) {
        return baseService.formatStartNodeShow(nodeFormatParamVo);
    }

    /**
     * 查询头部显示数据
     *
     * @param nodeFormatParamVo
     * @return
     */


    @Operation(summary = "查询头部显示数据", description = "查询头部显示数据")
    @PostMapping("queryHeaderShow")
    public R<TaskHeaderShowResultVO> queryHeaderShow(@RequestBody QueryFormListParamVo nodeFormatParamVo) {
        return baseService.queryHeaderShow(nodeFormatParamVo);
    }

    /**
     * 获取任务操作列表
     *
     * @param taskId 任务id
     * @return
     */

    @Operation(summary = "获取任务操作列表", description = "获取任务操作列表")
    @GetMapping("queryTaskOperData")
    public R<TaskOperDataResultVO> queryTaskOperData(String taskId) {
        return baseService.queryTaskOperData(taskId);
    }

    /**
     * 查询打印数据
     *
     * @param processInstanceId
     * @return
     */

    @Operation(summary = "查询打印数据", description = "查询打印数据")
    @GetMapping("queryPrintData")
    public R<PrintDataResultVO> queryPrintData(@NotBlank(message = "流程实例id不能为空") String processInstanceId) {
        return baseService.queryPrintData(processInstanceId);
    }

    /**
     * 获取用户默认的所有签署合同的印章url
     *
     * @param taskId 任务id
     * @return
     */

    @Operation(summary = "获取用户默认的所有签署合同的印章url", description = "获取用户默认的所有签署合同的印章url")
    @GetMapping("getUserSignContractUrl")
    public R getUserSignContractUrl(String taskId) {
        return baseService.getUserSignContractUrl(taskId);
    }

    /**
     * 查询投票结果信息
     *
     * @param taskParamDto
     * @return
     */
    @Operation(summary = "查询投票结果信息", description = "查询投票结果信息")
    @PostMapping("queryVoteResult")
    public R queryVoteResult(@RequestBody VoteResultParamDto taskParamDto) {
        return baseService.queryVoteResult(taskParamDto);
    }
    /**
     * 查询投票结果--选项信息
     *
     * @param taskParamDto
     * @return
     */
    @Operation(summary = "查询投票结果--选项信息", description = "查询投票结果--选项信息")
    @PostMapping("queryVoteSelectResult")
    public R queryVoteSelectResult(@RequestBody VoteResultParamDto taskParamDto) {
        return baseService.queryVoteSelectResult(taskParamDto);
    }
}

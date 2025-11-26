package cc.flyflow.biz.controller;

import cc.flyflow.biz.entity.ProcessGroup;
import cc.flyflow.biz.service.IProcessGroupService;
import cc.flyflow.inner.api.annos.WebResponseEncrypt;
import cc.flyflow.inner.api.config.log.ApiLogAnno;
import cc.flyflow.outer.api.dto.R;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 流程组接口
 */

@Tag(name = "流程组接口", description = "流程组接口")
@RestController
@RequestMapping(value = {"processGroup"})
public class ProcessGroupController {

    @Resource
    private IProcessGroupService processGroupService;

    /**
     * 组列表
     *
     * @return
     */

    @Operation(summary = "组列表", description = "组列表")
    @GetMapping("list")
    @WebResponseEncrypt
    public R<List<ProcessGroup>> queryList() {
        return processGroupService.queryList();
    }

    /**
     * 新增流程分组
     *
     * @param processGroup 分组名
     * @return 添加结果
     */


    @SaCheckPermission({"flow:group:add"})
    @Operation(summary = "新增流程分组", description = "新增流程分组")
    @PostMapping("create")
    @ApiLogAnno(title = "流程分组", desc = "'新增分组:'+#processGroup.groupName")
    public R<Object> create(@RequestBody ProcessGroup processGroup) {
        return processGroupService.create(processGroup);
    }

    /**
     * 上移排序
     *
     * @param processGroup 分组名
     * @return 添加结果
     */


    @SaCheckPermission({"flow:group:sort"})
    @Operation(summary = "上移排序", description = "上移排序")
    @PostMapping("topSort")
    @ApiLogAnno(title = "流程分组", desc = "'上移排序:'+#processGroup.id")
    public R<Object> topSort(@RequestBody ProcessGroup processGroup) {
        return processGroupService.topSort(processGroup);
    }

    /**
     * 下移排序
     *
     * @param processGroup 分组名
     * @return 添加结果
     */


    @SaCheckPermission({"flow:group:sort"})
    @Operation(summary = "下移排序", description = "下移排序")
    @PostMapping("bottomSort")
    @ApiLogAnno(title = "流程分组", desc = "'下移排序:'+#processGroup.id")
    public R<Object> bottomSort(@RequestBody ProcessGroup processGroup) {
        return processGroupService.bottomSort(processGroup);
    }

    /**
     * 修改流程分组
     *
     * @param processGroup 分组名
     * @return 添加结果
     */


    @SaCheckPermission({"flow:group:edit"})
    @Operation(summary = "修改流程分组", description = "修改流程分组")
    @PostMapping("edit")
    @ApiLogAnno(title = "流程分组", desc = "'修改分组:'+#processGroup.groupName")
    public R<Object> edit(@RequestBody ProcessGroup processGroup) {
        return processGroupService.edit(processGroup);
    }


    /**
     * 删除分组
     *
     * @param id
     * @return
     */


    @SaCheckPermission({"flow:group:delete"})
    @Parameter(name = "id", description = "", in = ParameterIn.PATH, required = true)
    @Operation(summary = "删除分组", description = "删除分组")
    @DeleteMapping("delete/{id}")
    @ApiLogAnno(title = "流程分组", desc = "'删除分组:'+#id")
    public R<Object> delete(@PathVariable String id) {
        return processGroupService.delete(id);
    }
}

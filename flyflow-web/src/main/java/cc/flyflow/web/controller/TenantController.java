package cc.flyflow.web.controller;

import cc.flyflow.biz.dto.response.tenant.OtherTenantDto;
import cc.flyflow.biz.local.service.ILocalTenantService;
import cc.flyflow.biz.service.ITenantBizService;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.PageResultDto;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 租户管理控制器
 */

@RestController
@RequestMapping(value = {"tenant"})
public class TenantController {

    @Resource
    private ILocalTenantService tenantService;

    @Resource
    private ITenantBizService tenantBizService;


    /**
     * 查询列表
     *
     * @param pageQueryDto
     * @return
     */
    @Operation(summary = "查询列表", description = "查询列表")
    @PostMapping("queryList")
    public R<PageResultDto<TenantDto>> queryList(@RequestBody PageQueryDto pageQueryDto) {
        return tenantBizService.queryList(pageQueryDto);
    }


    /**
     * 创建租户
     *
     * @return
     */
    @SaCheckPermission({"sys:tenant:add"})
    @PostMapping("save")
    public R save(@RequestBody TenantDto tenantDto) {
        return tenantService.save(tenantDto);
    }

    /**
     * 修改租户
     *
     * @param tenantDto
     * @return
     */
    @SaCheckPermission({"sys:tenant:edit"})
    @PostMapping("edit")
    public R edit(@RequestBody TenantDto tenantDto) {
        return tenantService.edit(tenantDto);
    }

    /**
     * 获取租户的菜单ID集合
     *
     * @return 菜单ID集合(包括按钮权限ID)
     */
    @GetMapping("getTenantMenuIds")
    public R<List<String>> getTenantMenuIds(String tenantId) {
        return tenantService.getTenantMenuIds(tenantId);
    }

    /**
     * 保存租户默认的外部任务对接人信息
     *
     * @param nodeUserList
     * @return
     */
    @SaCheckPermission({"sys:tenant:save_task_recipient"})
    @PutMapping("saveDefaultExternalTaskRecipientInfo")
    public R saveDefaultExternalTaskRecipientInfo(@RequestBody List<NodeUser> nodeUserList) {
        return tenantService.saveDefaultExternalTaskRecipientInfo(nodeUserList);
    }

    /**
     * 查询默认的外部对接人信息
     *
     * @return
     */
    @GetMapping("queryDefaultExternalTaskRecipientInfo")
    public R<List<NodeUser>> queryDefaultExternalTaskRecipientInfo() {
        return tenantService.queryDefaultExternalTaskRecipientInfo();
    }
    /**
     * 选择其他租户 不包括自己
     *
     * @return
     */
    @GetMapping("queryOtherTenantList")
    public R<List<OtherTenantDto>> queryOtherTenantList() {
        return tenantService.queryOtherTenantList();
    }
}

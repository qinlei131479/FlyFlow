package cc.flyflow.web.controller;

import cc.flyflow.biz.local.service.ILocalTenantService;
import cc.flyflow.biz.service.ITenantBizService;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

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
     * 同步所有的最新菜单到租户
     * @return
     */
    @SaCheckPermission({"sys:tenant:syncmenu"})
    @PostMapping("syncMenuToAllTenant")
    public R syncMenuToAllTenant() {
        return tenantBizService.syncMenuToAllTenant();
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

}

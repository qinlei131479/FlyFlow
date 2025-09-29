package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TenantDto;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.upms.dto.request.tenant.CreateTenantParam;
import cc.flyflow.upms.dto.request.tenant.EditTenantParam;
import cc.flyflow.upms.dto.response.OtherTenantDto;
import cc.flyflow.upms.service.ILocalTenantService;
import cc.flyflow.upms.service.ITenantBizService;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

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
    public R<Object> save(@RequestBody CreateTenantParam tenantDto) {
        return tenantService.create(tenantDto);
    }

    /**
     * 修改租户
     *
     * @param tenantDto
     * @return
     */
    @SaCheckPermission({"sys:tenant:edit"})
    @PostMapping("edit")
    public R<Object> edit(@RequestBody EditTenantParam tenantDto) {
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
    public R<Object> saveDefaultExternalTaskRecipientInfo(@RequestBody List<NodeUser> nodeUserList) {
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

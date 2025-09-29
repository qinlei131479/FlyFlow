package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.constants.ValidGroup;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.RoleDto;
import cc.flyflow.upms.dto.request.role.CreateRoleParam;
import cc.flyflow.upms.dto.request.role.DelRoleParam;
import cc.flyflow.upms.dto.request.role.EditRoleParam;
import cc.flyflow.upms.entity.Role;
import cc.flyflow.upms.service.ILocalRoleService;
import cc.flyflow.upms.service.IRoleBizService;
import cc.flyflow.upms.service.IRoleMenuService;
import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色
 */
@RestController
@RequestMapping(value = {"role"})
public class RoleController {


    @Resource
    private ILocalRoleService localRoleService;
    @Resource
    private IRoleMenuService roleMenuService;

    @Resource
    private IRoleBizService roleBizService;

    /**
     * 创建角色
     *
     * @param role
     * @return
     */
    @SaCheckPermission({"sys:role:add"})
    @PostMapping("create")
    public R<Object> create(@Validated(value = ValidGroup.Crud.Create.class) @RequestBody CreateRoleParam role) {
        return localRoleService.create(role);
    }

    /**
     * 修改角色
     *
     * @param roleDto
     * @return
     */
    @SaCheckPermission({"sys:role:edit"})
    @PutMapping("edit")
    public R<Object> edit(@RequestBody EditRoleParam roleDto) {
        return localRoleService.edit(roleDto);
    }


    /**
     * 删除角色
     *
     * @param role
     * @return
     */
    @SaCheckPermission({"sys:role:delete"})
    @SneakyThrows
    @DeleteMapping("delete")
    public R<Object> delete(@RequestBody DelRoleParam role) {

        return localRoleService.delete(role);

    }

    /**
     * 获取角色的菜单ID集合
     *
     * @param roleId 角色ID
     * @return 菜单ID集合(包括按钮权限ID)
     */
    @SaCheckPermission({"sys:role:perm"})
    @GetMapping("getRoleMenuIds")
    public R<List<String>> getRoleMenuIds(String roleId) {
        return roleMenuService.getRoleMenuIds(roleId);
    }

    /**
     * 修改角色权限
     *
     * @param roleId
     * @param menuIds
     * @return
     */
    @SaCheckPermission({"sys:role:perm"})
    @PutMapping("/{roleId}/menus")
    public R<Object> updateRoleMenus(
            @PathVariable String roleId,
            @RequestBody List<String> menuIds
    ) {
        return roleMenuService.updateRoleMenus(roleId, menuIds);

    }

    /**
     * 修改租户的权限
     *
     * @param tenantId
     * @param menuIds
     * @return
     */
    @SaCheckPermission({"sys:tenant:perm"})
    @PutMapping("/tenant/{tenantId}/menus")
    public R<Object> updateTenantMenus(
            @PathVariable String tenantId,
            @RequestBody List<String> menuIds
    ) {
        return roleMenuService.updateTenantMenus(tenantId, menuIds);

    }

    /**
     * 获取角色详细信息
     *
     * @param user
     * @return
     */
    @GetMapping("getDetail")
    public R<Role> getDetail(String id) {
        return R.success(localRoleService.getById(id));
    }


    /**
     * 查询所有角色
     *
     * @param pageDto
     * @return
     */
    @GetMapping("queryAll")
    public R<List<RoleDto>> queryAll() {
        return roleBizService.queryAll();
    }


}

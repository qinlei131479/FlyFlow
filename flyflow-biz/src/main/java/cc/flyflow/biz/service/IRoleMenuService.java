package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.RoleMenu;
import cc.flyflow.common.dto.R;
import com.mybatisflex.core.service.IService;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 角色和菜单关联表 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-10
 */
public interface IRoleMenuService extends IService<RoleMenu> {
    /**
     * 获取角色的菜单ID集合
     *
     * @param roleId 角色ID
     * @return 菜单ID集合(包括按钮权限ID)
     */
    R<List<String>> getRoleMenuIds(String roleId);

    /**
     * 修改角色的资源权限
     *
     * @param roleId
     * @param menuIds
     * @return
     */
    R updateRoleMenus(String roleId, List<String> menuIds);

    /**
     * 处理租户的菜单权限
     * @param tenantId
     * @param menuIds
     * @return
     */
    R updateTenantMenus(String tenantId, List<String> menuIds);

    /**
     * 根据角色id集合查询权限集合
     * @param roleKeySet
     * @return
     */
    R<Set<String>> listRolePerms(Set<String> roleKeySet);


}

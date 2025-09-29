package cc.flyflow.upms.service.impl;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.upms.entity.MenuTemplate;
import cc.flyflow.upms.entity.RoleMenu;
import cc.flyflow.upms.enums.MenuTypeEnum;
import cc.flyflow.upms.mapper.RoleMenuMapper;
import cc.flyflow.upms.service.IRoleMenuService;
import cc.flyflow.upms.service.ITenantClearService;
import cn.hutool.core.collection.CollUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static cc.flyflow.upms.entity.table.MenuTemplateTableDef.MENU_TEMPLATE;
import static cc.flyflow.upms.entity.table.RoleMenuTableDef.ROLE_MENU;

/**
 * <p>
 * 角色和菜单关联表 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-10
 */
@Service
public class RoleMenuServiceImpl extends ServiceImpl<RoleMenuMapper, RoleMenu> implements IRoleMenuService,
        ITenantClearService<RoleMenu> {


    /**
     * 获取角色的菜单ID集合
     *
     * @param roleId 角色ID
     * @return 菜单ID集合(包括按钮权限ID)
     */
    @Override
    public R<List<String>> getRoleMenuIds(String roleId) {


        List<String> list = TenantManager.withoutTenantCondition(() -> {
            QueryWrapper queryWrapper =
                    QueryWrapper.create().select(MENU_TEMPLATE.ID).from(ROLE_MENU.as("rm")).innerJoin(MENU_TEMPLATE).as("m").on(MENU_TEMPLATE.UNIQUE_ID.eq(ROLE_MENU.MENU_ID))
                            .where(ROLE_MENU.ROLE_ID.eq(roleId));
            return this.listAs(queryWrapper, String.class);
        });


        return R.success(list);
    }

    /**
     * 修改角色的资源权限
     *
     * @param roleId
     * @param menuIds
     * @return
     */
    @Override
    public R<Object> updateRoleMenus(String roleId, List<String> menuIds) {
        // 删除角色菜单
        this.remove(QueryWrapper.create().eq(RoleMenu::getRoleId, roleId));
        // 新增角色菜单
        if (CollUtil.isNotEmpty(menuIds)) {
            List<RoleMenu> roleMenus = menuIds.stream()
                    .map(menuId -> {
                        RoleMenu roleMenu = new RoleMenu();
                        roleMenu.setMenuId(menuId);
                        roleMenu.setRoleId(roleId);
                        return roleMenu;
                    })
                    .toList();
            this.saveBatch(roleMenus);
        }
        return R.success();
    }

    /**
     * 处理租户的菜单权限
     *
     * @param tenantId
     * @param menuIds
     * @return
     */
    @Transactional
    @Override
    public R<Object> updateTenantMenus(String tenantId, List<String> menuIds) {

        TenantManager.withoutTenantCondition(() -> {
            // 删除该租户下 没有指定菜单id的数据
            this.remove(QueryWrapper.create().notIn(RoleMenu::getMenuId, menuIds).eq(RoleMenu::getTenantId, tenantId));
            //删除超级管理员的所有权限
            this.remove(QueryWrapper.create().eq(RoleMenu::getRoleId, FlyFlowConstant.Organization.ROOT_ROLE).eq(RoleMenu::getTenantId, tenantId));

            // 给超级管理员赋值新的权限
            if (CollUtil.isNotEmpty(menuIds)) {
                List<RoleMenu> roleMenus = menuIds.stream()
                        .map(menuId -> {
                            RoleMenu roleMenu = new RoleMenu();
                            roleMenu.setMenuId(menuId);
                            roleMenu.setTenantId(tenantId);
                            roleMenu.setRoleId(FlyFlowConstant.Organization.ROOT_ROLE);
                            return roleMenu;
                        })
                        .toList();
                this.saveBatch(roleMenus);
            }
        });


        return R.success();
    }

    /**
     * 根据角色id集合查询权限集合
     *
     * @param roleKeySet
     * @return
     */
    @Override
    public R<Set<String>> listRolePerms(Set<String> roleKeySet) {
        List<String> list = TenantManager.withoutTenantCondition(() -> {
            QueryWrapper queryWrapper = QueryWrapper.create().select(MENU_TEMPLATE.PERM).from(MENU_TEMPLATE.as("mtp"))
                    .leftJoin(ROLE_MENU.as("rm")).on(MENU_TEMPLATE.UNIQUE_ID.eq(ROLE_MENU.MENU_ID))
                    .where(MENU_TEMPLATE.TYPE.eq(MenuTypeEnum.BUTTON.getValue())).isNotNull(MenuTemplate::getPerm).in(RoleMenu::getRoleId,
                            roleKeySet).eq(RoleMenu::getTenantId, TenantUtil.get());
            return this.listAs(queryWrapper, String.class);
        });


        return R.success(CollUtil.newHashSet(list));
    }
}

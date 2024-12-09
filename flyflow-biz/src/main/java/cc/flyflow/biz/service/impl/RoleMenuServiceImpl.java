package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.constants.MenuTypeEnum;
import cc.flyflow.biz.entity.MenuTemplate;
import cc.flyflow.biz.entity.RoleMenu;
import cc.flyflow.biz.mapper.RoleMenuMapper;
import cc.flyflow.biz.service.IRoleMenuService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cc.flyflow.biz.entity.table.MenuTemplateTableDef.MENU_TEMPLATE;
import static cc.flyflow.biz.entity.table.RoleMenuTableDef.ROLE_MENU;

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


        List<String> list;
        try {
            TenantManager.ignoreTenantCondition();
            QueryWrapper queryWrapper =
                    QueryWrapper.create().select(MENU_TEMPLATE.ID).from(ROLE_MENU.as("rm")).innerJoin(MENU_TEMPLATE).as("m").on(MENU_TEMPLATE.UNIQUE_ID.eq(ROLE_MENU.MENU_ID))
                            .where(ROLE_MENU.ROLE_ID.eq(roleId));
            list = this.listAs(queryWrapper, String.class);
        } finally {
            TenantManager.restoreTenantCondition();
        }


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
    public R updateRoleMenus(String roleId, List<String> menuIds) {
        // 删除角色菜单
        this.remove(QueryWrapper.create().eq(RoleMenu::getRoleId, roleId));
        // 新增角色菜单
        if (CollectionUtil.isNotEmpty(menuIds)) {
            List<RoleMenu> roleMenus = menuIds.stream()
                    .map(menuId -> {
                        RoleMenu roleMenu = new RoleMenu();
                        roleMenu.setMenuId(menuId);
                        roleMenu.setRoleId(roleId);
                        return roleMenu;
                    })
                    .collect(Collectors.toList());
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
    public R updateTenantMenus(String tenantId, List<String> menuIds) {
        try {
            TenantManager.ignoreTenantCondition();
            // 删除该租户下 没有指定菜单id的数据
            this.remove(QueryWrapper.create().notIn(RoleMenu::getMenuId, menuIds).eq(RoleMenu::getTenantId, tenantId));
            //删除超级管理员的所有权限
            this.remove(QueryWrapper.create().eq(RoleMenu::getRoleId, FlyFlowConstant.Organization.ROOT_ROLE).eq(RoleMenu::getTenantId, tenantId));

            // 给超级管理员赋值新的权限
            if (CollectionUtil.isNotEmpty(menuIds)) {
                List<RoleMenu> roleMenus = menuIds.stream()
                        .map(menuId -> {
                            RoleMenu roleMenu = new RoleMenu();
                            roleMenu.setMenuId(menuId);
                            roleMenu.setTenantId(tenantId);
                            roleMenu.setRoleId(FlyFlowConstant.Organization.ROOT_ROLE);
                            return roleMenu;
                        })
                        .collect(Collectors.toList());
                this.saveBatch(roleMenus);
            }
        } finally {
            TenantManager.restoreTenantCondition();
        }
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
        List<String> list;
        try {
            TenantManager.ignoreTenantCondition();
            QueryWrapper queryWrapper = QueryWrapper.create().select(MENU_TEMPLATE.PERM).from(MENU_TEMPLATE.as("m"))
                    .leftJoin(ROLE_MENU.as("rm")).on(MENU_TEMPLATE.UNIQUE_ID.eq(ROLE_MENU.MENU_ID))
                    .where(MENU_TEMPLATE.TYPE.eq(MenuTypeEnum.BUTTON.getValue())).isNotNull(MenuTemplate::getPerm).in(RoleMenu::getRoleId,
                            roleKeySet).in(RoleMenu::getTenantId,
                            TenantUtil.get());
            list = this.listAs(queryWrapper, String.class);
        } finally {
            TenantManager.restoreTenantCondition();
        }
        return R.success(CollUtil.newHashSet(list));
    }
}

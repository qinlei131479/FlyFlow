package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.RoleMenu;
import cc.flyflow.biz.mapper.RoleMenuMapper;
import cc.flyflow.biz.service.IRoleMenuService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.common.dto.R;
import cn.hutool.core.collection.CollectionUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static cc.flyflow.biz.entity.table.MenuTableDef.MENU;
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


        QueryWrapper queryWrapper = QueryWrapper.create().select(MENU.ID).from(ROLE_MENU.as("rm")).innerJoin(MENU).as("m").on(MENU.UNIQUE_ID.eq(ROLE_MENU.MENU_ID))
                .where(ROLE_MENU.ROLE_ID.eq(roleId));
        List<String> list = this.listAs(queryWrapper,String.class);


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
}

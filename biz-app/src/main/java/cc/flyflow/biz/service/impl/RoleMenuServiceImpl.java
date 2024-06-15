package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.Menu;
import cc.flyflow.biz.entity.RoleMenu;
import cc.flyflow.biz.mapper.RoleMenuMapper;
import cc.flyflow.biz.service.IRoleMenuService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.common.dto.R;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 角色和菜单关联表 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-10
 */
@Service
public class RoleMenuServiceImpl extends MPJBaseServiceImpl<RoleMenuMapper, RoleMenu> implements IRoleMenuService, ITenantClearService {

    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
    /**
     * 获取角色的菜单ID集合
     *
     * @param roleId 角色ID
     * @return 菜单ID集合(包括按钮权限ID)
     */
    @Override
    public R<List<String>> getRoleMenuIds(String roleId) {

        MPJLambdaWrapper<RoleMenu> lambdaWrapper = new MPJLambdaWrapper<>();
        lambdaWrapper.select(Menu::getId)
                .innerJoin(Menu.class, Menu::getUniqueId, RoleMenu::getMenuId)
                .eq(RoleMenu::getRoleId, roleId);
        List<String> longList = this.selectJoinList(String.class, lambdaWrapper);

        return R.success(longList);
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
        this.remove(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, roleId));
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

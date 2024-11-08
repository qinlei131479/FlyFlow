package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.bo.RouteBO;
import cc.flyflow.biz.constants.MenuTypeEnum;
import cc.flyflow.biz.entity.Menu;
import cc.flyflow.biz.entity.RoleMenu;
import cc.flyflow.biz.mapper.MenuMapper;
import cc.flyflow.biz.service.IMenuService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.biz.vo.MenuVO;
import cc.flyflow.biz.vo.RouteVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.R;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cc.flyflow.biz.entity.table.MenuTableDef.MENU;
import static cc.flyflow.biz.entity.table.RoleMenuTableDef.ROLE_MENU;

/**
 * <p>
 * 菜单管理 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-10
 */
@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements IMenuService, ITenantClearService<Menu> {



    /**
     * 路由列表
     *
     * @return
     */
    @Override
    public R routes() {


        QueryWrapper queryWrapper = QueryWrapper.create().select(MENU.ID, MENU.UNIQUE_ID, MENU.NAME, MENU.PARENT_ID, MENU.PATH, MENU.COMPONENT,
                        MENU.ICON, MENU.VISIBLE, MENU.REDIRECT, MENU.TYPE, ROLE_MENU.ROLE_ID)
                .from(MENU).innerJoin(ROLE_MENU).on(MENU.UNIQUE_ID.eq(ROLE_MENU.MENU_ID))
                .where(MENU.TYPE.ne(MenuTypeEnum.BUTTON.getValue())).orderBy(MENU.SORT, true);

        List<Menu> list = this.list(queryWrapper);
        List<RouteBO> tempMenuList = BeanUtil.copyToList(list, RouteBO.class);

        List<String> collect = tempMenuList.stream().map(RouteBO::getId).distinct().collect(Collectors.toList());

        List<RouteBO> menuList=new ArrayList<>();
        for (String aLong : collect) {
            List<RouteBO> collect1 = tempMenuList.stream().filter(w -> w.getId().equals(aLong)).collect(Collectors.toList());
            RouteBO routeBO = collect1.get(0);
            List<String> collect2 = collect1.stream().map(RouteBO::getRoleId).collect(Collectors.toList());
            routeBO.setRoles(collect2);
            menuList.add(routeBO);
        }

        List<RouteVO> routeVOS = recurRoutes(FlyFlowConstant.Organization.MENU_ROOT_ID, menuList);
        return R.success(routeVOS);
    }

    /**
     * 根据角色id集合查询权限集合
     *
     * @param roleKeySet
     * @return
     */
    @Override
    public R<Set<String>> listRolePerms(Set<String> roleKeySet) {

        QueryWrapper queryWrapper = QueryWrapper.create().select(MENU.PERM).from(MENU.as("m"))
                .leftJoin(ROLE_MENU.as("rm")).on(MENU.UNIQUE_ID.eq(ROLE_MENU.MENU_ID))
                .where(MENU.TYPE.eq(MenuTypeEnum.BUTTON.getValue())).isNotNull(Menu::getPerm).in(RoleMenu::getRoleId,
                        roleKeySet);
        List<String> list = this.listAs(queryWrapper, String.class);
        return R.success(CollUtil.newHashSet(list));
    }

    /**
     * 树形显示菜单
     *
     * @return
     */
    @Override
    public R treeAll(String keywords, Integer status) {

        List<Menu> menus = this.list(QueryWrapper.create() .like( Menu::getName,keywords,StrUtil.isNotBlank(keywords))
                .orderBy(Menu::getSort,true)

        );

        Set<String> parentIds = menus.stream()
                .map(Menu::getParentId)
                .collect(Collectors.toSet());

        Set<String> menuIds = menus.stream()
                .map(Menu::getId)
                .collect(Collectors.toSet());

        List<String> rootIds = CollectionUtil.subtractToList(parentIds, menuIds); // 求差集，得到 parentIds 中 menuIds 没有的元素

        List<MenuVO> list = new ArrayList<>();
        for (String rootId : rootIds) {
            list.addAll(recurMenus(rootId, menus)); // 递归
        }
        return R.success(list);
    }


    /**
     * 递归生成菜单列表
     *
     * @param parentId 父级ID
     * @param menuList 菜单列表
     * @return
     */
    private List<MenuVO> recurMenus(String parentId, List<Menu> menuList) {
        return CollectionUtil.emptyIfNull(menuList)
                .stream()
                .filter(menu -> menu.getParentId().equals(parentId))
                .map(entity -> {
                    MenuVO menuVO = BeanUtil.copyProperties(entity, MenuVO.class);
                    List<MenuVO> children = recurMenus(entity.getId(), menuList);
                    menuVO.setChildren(children);
                    return menuVO;
                }).collect(Collectors.toList());
    }
    /**
     * 递归生成菜单路由层级列表
     *
     * @param parentId 父级ID
     * @param menuList 菜单列表
     * @return
     */
    private List<RouteVO> recurRoutes(String parentId, List<RouteBO> menuList) {
        return CollectionUtil.emptyIfNull(menuList).stream()
                .filter(menu -> menu.getParentId().equals(parentId))
                .map(menu -> {
                    RouteVO routeVO = new RouteVO();
                    MenuTypeEnum menuTypeEnum = menu.getType();
                    if (MenuTypeEnum.MENU.equals(menuTypeEnum)) {
                        String routeName = StringUtils.capitalize(StrUtil.toCamelCase(menu.getPath(), '-')); // 路由 name 需要驼峰，首字母大写
                        routeVO.setName(routeName); //  根据name路由跳转 this.$router.push({name:xxx})
                    }
                    routeVO.setPath(menu.getPath()); // 根据path路由跳转 this.$router.push({path:xxx})
                    routeVO.setRedirect(menu.getRedirect());
                    routeVO.setComponent(menu.getComponent());

                    RouteVO.Meta meta = new RouteVO.Meta();
                    meta.setTitle(menu.getName());
                    meta.setIcon(menu.getIcon());
                    meta.setRoles(menu.getRoles());
                    meta.setHidden(StatusEnum.DISABLE.getValue().equals(menu.getVisible()));
                    meta.setKeepAlive(true);
                    routeVO.setMeta(meta);

                    List<RouteVO> children = recurRoutes(menu.getId(), menuList);
                    routeVO.setChildren(children);
                    return routeVO;
                }).collect(Collectors.toList());
    }

}

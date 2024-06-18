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
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 菜单管理 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-10
 */
@Service
public class MenuServiceImpl extends MPJBaseServiceImpl<MenuMapper, Menu> implements IMenuService, ITenantClearService {
    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
    @PostConstruct
    public void init() {

//        IMenuTemplateService service = SpringUtil.getBean(IMenuTemplateService.class);
//        List<MenuTemplate> list = service.lambdaQuery().list();
//        for (MenuTemplate menuTemplate : list) {
//            Menu menu = BeanUtil.copyProperties(menuTemplate, Menu.class);
//            menu.setTenantId("1");
//            this.save(menu);
//
//            RoleMenu entity = new RoleMenu();
//            entity.setRoleId("ADMIN");
//            entity.setMenuId(menu.getId());
//            entity.setTenantId("1");
//
//
//            roleMenuService.save(entity);
//        }


    }

    /**
     * 路由列表
     *
     * @return
     */
    @Override
    public R routes() {

        MPJLambdaWrapper<Menu> lambdaQueryWrapper=new MPJLambdaWrapper<Menu>()
                .select(
                        Menu::getId,
                        Menu::getUniqueId,
                        Menu::getName,
                        Menu::getParentId,
                        Menu::getPath,
                        Menu::getComponent,
                        Menu::getIcon,
                        Menu::getVisible,
                        Menu::getRedirect,
                        Menu::getType
                        )
                .select(RoleMenu::getRoleId)
                .innerJoin(RoleMenu.class,RoleMenu::getMenuId,Menu::getUniqueId)
                .ne(Menu::getType, MenuTypeEnum.BUTTON.getValue())
                .orderByAsc(Menu::getSort)
                ;

        List<RouteBO> tempMenuList = this.selectJoinList(RouteBO.class,lambdaQueryWrapper);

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

        MPJLambdaWrapper<Menu> lambdaQueryWrapper=new MPJLambdaWrapper<Menu>()
                .distinct()
                .select(
                        Menu::getPerm
                )
                .leftJoin(RoleMenu.class,RoleMenu::getMenuId,Menu::getUniqueId)
                .eq(Menu::getType, MenuTypeEnum.BUTTON.getValue())
                .isNotNull(Menu::getPerm)
                .in(RoleMenu::getRoleId,roleKeySet)
                ;
        List<String> strings = this.selectJoinList(String.class, lambdaQueryWrapper);
        return R.success(CollUtil.newHashSet(strings));
    }

    /**
     * 树形显示菜单
     *
     * @return
     */
    @Override
    public R treeAll(String keywords, Integer status) {

        List<Menu> menus = this.list(new LambdaQueryWrapper<Menu>()
                .like(StrUtil.isNotBlank(keywords), Menu::getName,keywords)
                .orderByAsc(Menu::getSort)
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

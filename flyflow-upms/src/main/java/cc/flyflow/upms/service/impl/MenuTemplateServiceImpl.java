package cc.flyflow.upms.service.impl;


import cc.flyflow.inner.api.api.upms.UserApi;
import cc.flyflow.inner.api.config.RolePermissionConfigVO;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.upms.dto.menu.RouteBO;
import cc.flyflow.upms.dto.menu.RouteVO;
import cc.flyflow.upms.dto.request.menu.CreateMenuDto;
import cc.flyflow.upms.dto.request.menu.DelMenuDto;
import cc.flyflow.upms.dto.request.menu.EditMenuDto;
import cc.flyflow.upms.dto.response.menu.MenuTreeDto;
import cc.flyflow.upms.entity.MenuTemplate;
import cc.flyflow.upms.entity.RoleMenu;
import cc.flyflow.upms.enums.MenuTypeEnum;
import cc.flyflow.upms.mapper.MenuTemplateMapper;
import cc.flyflow.upms.service.IMenuTemplateService;
import cc.flyflow.upms.utils.DataUtils;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cc.flyflow.upms.entity.table.MenuTemplateTableDef.MENU_TEMPLATE;
import static cc.flyflow.upms.entity.table.RoleMenuTableDef.ROLE_MENU;

/**
 * @author xiaoge
 * @description
 * @date 2023-11-02 09:54
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuTemplateServiceImpl extends ServiceImpl<MenuTemplateMapper, MenuTemplate> implements IMenuTemplateService {


    private final RolePermissionConfigVO rolePermissionConfigVO;

    private final UserApi userApi;

    /**
     * 树形显示菜单
     *
     * @param keywords
     * @param status
     * @return
     */
    @Override
    public R<List<MenuTreeDto>> treeAll(String keywords, Integer status) {

        List<MenuTreeDto> menuVOS = TenantManager.withoutTenantCondition(() -> {
            List<MenuTemplate> menus = this.list(QueryWrapper.create().like(MenuTemplate::getTitle, keywords,
                            CharSequenceUtil.isNotBlank(keywords))
                    .orderBy(MenuTemplate::getSort, true)
                    .orderBy(MenuTemplate::getCreateTime, true)

            );

            Set<String> parentIds = menus.stream()
                    .map(MenuTemplate::getParentId)
                    .collect(Collectors.toSet());

            Set<String> menuIds = menus.stream()
                    .map(MenuTemplate::getId)
                    .collect(Collectors.toSet());

            List<String> rootIds = CollUtil.subtractToList(parentIds, menuIds); // 求差集，得到 parentIds 中 menuIds 没有的元素

            List<MenuTreeDto> list = new ArrayList<>();
            for (String rootId : rootIds) {
                list.addAll(recurMenus(rootId, menus)); // 递归
            }
            return list;
        });


        return R.success(menuVOS);

    }

    /**
     * 递归生成菜单列表
     *
     * @param parentId 父级ID
     * @param menuList 菜单列表
     * @return
     */
    private List<MenuTreeDto> recurMenus(String parentId, List<MenuTemplate> menuList) {
        return CollUtil.emptyIfNull(menuList)
                .stream()
                .filter(menu -> menu.getParentId().equals(parentId))
                .map(entity -> {
                    MenuTreeDto menuVO = BeanUtil.copyProperties(entity, MenuTreeDto.class);
                    List<MenuTreeDto> children = recurMenus(entity.getId(), menuList);
                    menuVO.setChildren(children);
                    return menuVO;
                }).toList();
    }


    /**
     * 创建菜单
     *
     * @param menuVO
     * @return
     */
    @Override
    public R<Object> create(CreateMenuDto menuVO) {


        return TenantManager.withoutTenantCondition(() -> {


            //权限标识
            if (CharSequenceUtil.isNotBlank(menuVO.getPerm())) {
                Long count = this.count(QueryWrapper.create().eq(MenuTemplate::getPerm, menuVO.getPerm()));

                if (count > 0) {
                    return R.fail("权限标识已存在");
                }

            }

            //路由路径
            if (CharSequenceUtil.isNotBlank(menuVO.getPath())) {
                Long count = this.count(QueryWrapper.create().eq(MenuTemplate::getPath, menuVO.getPath()));


                if (count > 0) {
                    return R.fail("路由路径已存在");
                }

            }

            //组件路径
            if (CharSequenceUtil.isNotBlank(menuVO.getComponent())) {
                Long count = this.count(QueryWrapper.create().ne(MenuTemplate::getType, MenuTypeEnum.CATALOG.getValue()).eq(MenuTemplate::getComponent, menuVO.getComponent()));


                if (count > 0) {
                    return R.fail("组件路径已存在");
                }
            }

            MenuTemplate menu = BeanUtil.copyProperties(menuVO, MenuTemplate.class, "type");

            menu.setType(menuVO.getType().getValue());
            if (menu.getType() == MenuTypeEnum.MENU.getValue().intValue() && !CharSequenceUtil.startWith(menu.getPath(), "/")) {
                return R.fail("路由路径[{}]非[/]开头", menu.getPath());
            }


            if (menu.getType() == MenuTypeEnum.CATALOG.getValue().intValue()) {
                if (CharSequenceUtil.equals(menu.getParentId(), "0") && !menu.getPath().startsWith("/")) {
                    menu.setPath("/" + menu.getPath()); // 一级目录需以 / 开头
                }
                menu.setComponent("Layout");
            }
            if (menu.getType() == MenuTypeEnum.EXTLINK.getValue().intValue()) {
                menu.setComponent(null);
            }


            menu.setUniqueId(IdUtil.fastSimpleUUID());
            this.save(menu);
            return R.success();
        });

    }

    /**
     * 编辑菜单
     *
     * @param menuVO
     * @return
     */
    @Override
    public R<Object> edit(EditMenuDto menuVO) {


        return TenantManager.withoutTenantCondition(() -> {

            if (menuVO.getId().equals(menuVO.getParentId())) {
                return R.fail("不能修改上级为自己");
            }


            List<MenuTemplate> menuList = DataUtils.selectChildrenByMenu(menuVO.getId(), this.list());


            boolean match = menuList.stream().anyMatch(w -> w.getId().equals(menuVO.getParentId()));

            if (match) {
                return R.fail("上级菜单不能为自己的子级菜单");
            }

            //权限标识
            if (CharSequenceUtil.isNotBlank(menuVO.getPerm())) {
                Long count = this.count(QueryWrapper.create().eq(MenuTemplate::getPerm, menuVO.getPerm()).ne(MenuTemplate::getId, menuVO.getId()));

                if (count > 0) {
                    return R.fail("权限标识已存在");
                }

            }

            //路由路径
            if (CharSequenceUtil.isNotBlank(menuVO.getPath())) {
                Long count = this.count(QueryWrapper.create().eq(MenuTemplate::getPath, menuVO.getPath()).ne(MenuTemplate::getId, menuVO.getId()));

                if (count > 0) {
                    return R.fail("路由路径已存在");
                }

            }

            //组件路径
            if (CharSequenceUtil.isNotBlank(menuVO.getComponent())) {
                Long count = this.count(QueryWrapper.create().ne(MenuTemplate::getType, MenuTypeEnum.CATALOG.getValue())
                        .eq(MenuTemplate::getComponent, menuVO.getComponent())
                        .ne(MenuTemplate::getId, menuVO.getId()));
                if (count > 0) {
                    return R.fail("组件路径已存在");

                }
            }


            MenuTemplate menu = BeanUtil.copyProperties(menuVO, MenuTemplate.class, "type");
            menu.setType(menuVO.getType().getValue());

            if (menu.getType() == MenuTypeEnum.MENU.getValue().intValue() && !CharSequenceUtil.startWith(menu.getPath(), "/")) {

                return R.fail("路由路径[{}]非[/]开头", menu.getPath());

            }

            this.updateById(menu);
            return R.success();
        });

    }

    /**
     * 删除菜单
     *
     * @param menuVO
     * @return
     */
    @Transactional
    @Override
    public R<Object> delete(DelMenuDto menuVO) {


        TenantManager.withoutTenantCondition(() -> {
            List<MenuTemplate> menuList = DataUtils.selectChildrenByMenu(menuVO.getId(), this.list());


            Set<String> menuIdSet = menuList.stream().map(MenuTemplate::getId).collect(Collectors.toSet());
            this.removeByIds(menuIdSet);


        });

        return R.success();

    }

    /**
     * 路由列表
     *
     * @return
     */
    @Override
    public R<List<RouteVO>> routes() {

        return TenantManager.withoutTenantCondition(() -> {
            QueryWrapper queryWrapper = QueryWrapper.create().select(MENU_TEMPLATE.ID, MENU_TEMPLATE.UNIQUE_ID, MENU_TEMPLATE.NAME, MENU_TEMPLATE.PARENT_ID, MENU_TEMPLATE.PATH, MENU_TEMPLATE.COMPONENT,
                            MENU_TEMPLATE.ICON, MENU_TEMPLATE.VISIBLE, MENU_TEMPLATE.REDIRECT, MENU_TEMPLATE.TYPE,
                            MENU_TEMPLATE.TITLE)
                    .from(MENU_TEMPLATE)

                    .where(MENU_TEMPLATE.TYPE.ne(MenuTypeEnum.BUTTON.getValue()))

                    .orderBy(MENU_TEMPLATE.SORT, true);
            if (!rolePermissionConfigVO.getAllPermission()) {
                //不是所有的

                List<String> roleIdList = ApiStrategyFactory.getStrategy().loadRoleIdListByUserId(UserUtil.getCurrentUserId());

//                List<String> roleIdList = userApi.loadRoleIdListByUserId(UserUtil.getCurrentUserId());
                if (CollUtil.isEmpty(roleIdList)) {
                    return R.success(new ArrayList<>());
                }
                queryWrapper = queryWrapper.select(ROLE_MENU.ROLE_ID).innerJoin(ROLE_MENU).on(MENU_TEMPLATE.UNIQUE_ID.eq(ROLE_MENU.MENU_ID))
                        .eq(RoleMenu::getTenantId, TenantUtil.get())
                        .in(RoleMenu::getRoleId, roleIdList);
            }

            List<MenuTemplate> list = this.list(queryWrapper);
            List<RouteBO> tempMenuList = BeanUtil.copyToList(list, RouteBO.class);

            List<String> collect = tempMenuList.stream().map(RouteBO::getId).distinct().toList();

            List<RouteBO> menuList = new ArrayList<>();
            for (String aLong : collect) {
                List<RouteBO> collect1 = tempMenuList.stream().filter(w -> w.getId().equals(aLong)).toList();
                RouteBO routeBO = collect1.get(0);
                List<String> collect2 = collect1.stream().map(RouteBO::getRoleId).filter(CharSequenceUtil::isNotBlank
                ).toList();
                routeBO.setRoles(collect2);
                menuList.add(routeBO);
            }

            List<RouteVO> routeVOS = recurRoutes(FlyFlowConstant.Organization.MENU_ROOT_ID, menuList);
            return R.success(routeVOS);
        });


    }

    /**
     * 递归生成菜单路由层级列表
     *
     * @param parentId 父级ID
     * @param menuList 菜单列表
     * @return
     */
    private List<RouteVO> recurRoutes(String parentId, List<RouteBO> menuList) {
        return CollUtil.emptyIfNull(menuList).stream()
                .filter(menu -> menu.getParentId().equals(parentId))
                .map(menu -> {
                    RouteVO routeVO = new RouteVO();
                    MenuTypeEnum menuTypeEnum = menu.getType();
                    if (MenuTypeEnum.MENU.equals(menuTypeEnum)) {
                        routeVO.setName(menu.getName()); //  根据name路由跳转 this.$router.push({name:xxx})
                    }
                    routeVO.setPath(menu.getPath()); // 根据path路由跳转 this.$router.push({path:xxx})
                    routeVO.setRedirect(menu.getRedirect());
                    routeVO.setComponent(menu.getComponent());

                    RouteVO.Meta meta = new RouteVO.Meta();
                    meta.setTitle(menu.getTitle());
                    meta.setIcon(menu.getIcon());
                    meta.setRoles(menu.getRoles());
                    meta.setRank(menu.getSort());
                    meta.setShowLink(!StatusEnum.DISABLE.getValue().equals(menu.getVisible()));
                    meta.setKeepAlive(false);
                    routeVO.setMeta(meta);

                    List<RouteVO> children = recurRoutes(menu.getId(), menuList);
                    routeVO.setChildren(children);
                    return routeVO;
                }).toList();
    }
}

package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.constants.MenuTypeEnum;
import cc.flyflow.biz.entity.Menu;
import cc.flyflow.biz.entity.MenuTemplate;
import cc.flyflow.biz.entity.RoleMenu;
import cc.flyflow.biz.mapper.MenuTemplateMapper;
import cc.flyflow.biz.service.IMenuService;
import cc.flyflow.biz.service.IMenuTemplateService;
import cc.flyflow.biz.service.IRoleMenuService;
import cc.flyflow.biz.utils.DataUtil;
import cc.flyflow.biz.vo.MenuVO;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.keygen.impl.SnowFlakeIDKeyGenerator;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-02 09:54
 */
@Slf4j
@Service
public class MenuTemplateServiceImpl extends ServiceImpl<MenuTemplateMapper, MenuTemplate> implements IMenuTemplateService {

    @Resource
    private IRoleMenuService roleMenuService;


    @PostConstruct
    public void init() {
        try {
            TenantManager.ignoreTenantCondition();

            List<MenuTemplate> list = this.list(QueryWrapper.create().isNull(MenuTemplate::getUniqueId));
            for (MenuTemplate menuTemplate : list) {
                menuTemplate.setUniqueId(IdUtil.fastSimpleUUID());
                this.updateById(menuTemplate);
            }
        } finally {
            TenantManager.restoreTenantCondition();

        }
    }


    /**
     * 树形显示菜单
     *
     * @param keywords
     * @param status
     * @return
     */
    @Override
    public R treeAll(String keywords, Integer status) {
        try {
            TenantManager.ignoreTenantCondition();

            List<MenuTemplate> menus = this.list(QueryWrapper.create()  .like( MenuTemplate::getName, keywords,StrUtil.isNotBlank(keywords))
                    .orderBy(MenuTemplate::getSort,true)
                    .orderBy(MenuTemplate::getCreateTime,true)

            );

            Set<String> parentIds = menus.stream()
                    .map(MenuTemplate::getParentId)
                    .collect(Collectors.toSet());

            Set<String> menuIds = menus.stream()
                    .map(MenuTemplate::getId)
                    .collect(Collectors.toSet());

            List<String> rootIds = CollectionUtil.subtractToList(parentIds, menuIds); // 求差集，得到 parentIds 中 menuIds 没有的元素

            List<MenuVO> list = new ArrayList<>();
            for (String rootId : rootIds) {
                list.addAll(recurMenus(rootId, menus)); // 递归
            }
            return R.success(list);
        } finally {
            TenantManager.restoreTenantCondition();

        }
    }

    /**
     * 递归生成菜单列表
     *
     * @param parentId 父级ID
     * @param menuList 菜单列表
     * @return
     */
    private List<MenuVO> recurMenus(String parentId, List<MenuTemplate> menuList) {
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
     * 复制新租户的菜单
     *
     * @param roleId
     * @param tenantId
     * @return
     */
    @Transactional
    @Override
    public R copyNewTenantMenu(String roleId, String tenantId) {

        TenantUtil.put(tenantId);

        try {


            IMenuService menuService = SpringUtil.getBean(IMenuService.class);
            //先删除


            List<Menu> menuList = menuService.list();

            List<MenuTemplate> list;
            try {
                TenantManager.ignoreTenantCondition();

                list = this

                        .list(QueryWrapper.create()   .eq(
                                MenuTemplate::getTenant, true,!StrUtil.equals(tenantId, FlyFlowConstant.Organization.DEFAULT_TENANT_ID)));
            } finally {
                TenantManager.restoreTenantCondition();

            }

            Map<String, String> menuIdMapping = new HashMap<>();
            for (MenuTemplate menuTemplate : list) {

                Menu menu =
                        menuList.stream().filter(w -> menuTemplate.getUniqueId().equals(w.getUniqueId())).findFirst().orElse(null);
                if (menu != null) {
                    menuIdMapping.put(menuTemplate.getId(), menu.getId());

                    continue;

                }

                SnowFlakeIDKeyGenerator snowFlakeIDKeyGenerator = new SnowFlakeIDKeyGenerator();
                Long id = snowFlakeIDKeyGenerator.nextId();

                menuIdMapping.put(menuTemplate.getId(), String.valueOf(id));


            }
            for (MenuTemplate menuTemplate : list) {

                Menu oriMenu = menuList.stream().filter(w -> menuTemplate.getUniqueId().equals(w.getUniqueId())).findFirst().orElse(null);
                if (oriMenu != null) {
                    //修改

                    Menu menu = BeanUtil.copyProperties(menuTemplate, Menu.class);

                    menu.setTenantId(tenantId);
                    menu.setId(menuIdMapping.get(menuTemplate.getId()));
                    if (!menu.getParentId().equals(FlyFlowConstant.Organization.MENU_ROOT_ID)) {
                        menu.setParentId(menuIdMapping.get(menu.getParentId()));
                    }
                    menu.setId(oriMenu.getId());
                    menuService.updateById(menu);
                    continue;
                }


                Menu menu = BeanUtil.copyProperties(menuTemplate, Menu.class);
                menu.setTenantId(tenantId);
                menu.setId(menuIdMapping.get(menuTemplate.getId()));
                if (!menu.getParentId().equals(FlyFlowConstant.Organization.MENU_ROOT_ID)) {
                    menu.setParentId(menuIdMapping.get(menu.getParentId()));
                }

                menuService.save(menu);

                RoleMenu entity = new RoleMenu();
                entity.setRoleId(roleId);
                entity.setMenuId(menu.getUniqueId());
                entity.setTenantId(tenantId);


                roleMenuService.save(entity);
            }
        } finally {
            TenantUtil.clear();

        }

        return R.success();
    }


    /**
     * 创建菜单
     *
     * @param menuVO
     * @return
     */
    @Override
    public R create(MenuVO menuVO) {

        try {
            TenantManager.ignoreTenantCondition();
            //权限标识
            if (StrUtil.isNotBlank(menuVO.getPerm())) {
                Long count = this.count(QueryWrapper.create().eq(MenuTemplate::getPerm, menuVO.getPerm()));
                if (count > 0) {
                    return R.fail("权限标识已存在");

                }
            }

            //路由路径
            if (StrUtil.isNotBlank(menuVO.getPath())) {
                Long count = this.count(QueryWrapper.create().eq(MenuTemplate::getPath, menuVO.getPath()));
                if (count > 0) {
                    return R.fail("路由路径已存在");

                }
            }

            //组件路径
            if (StrUtil.isNotBlank(menuVO.getComponent())) {
                Long count = this.count(QueryWrapper.create().ne(MenuTemplate::getType, MenuTypeEnum.CATALOG.getValue()).eq(MenuTemplate::getComponent, menuVO.getComponent()));
                if (count > 0) {
                    return R.fail("组件路径已存在");

                }
            }

            MenuTemplate menu = BeanUtil.copyProperties(menuVO, MenuTemplate.class, "type");

            menu.setType(menuVO.getType().getValue());
            if (menu.getType() == MenuTypeEnum.MENU.getValue().intValue()) {
                if (!StrUtil.startWith(menu.getPath(), "/")) {
                    return R.fail("路由路径[{}]非[/]开头", menu.getPath());
                }
            }

            if (menu.getType() == MenuTypeEnum.CATALOG.getValue().intValue()) {
                if (StrUtil.equals(menu.getParentId(), "0") && !menu.getPath().startsWith("/")) {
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
        } finally {
            TenantManager.restoreTenantCondition();
        }
    }

    /**
     * 编辑菜单
     *
     * @param menuVO
     * @return
     */
    @Override
    public R edit(MenuVO menuVO) {

        try {
            TenantManager.ignoreTenantCondition();

            if (menuVO.getId().equals(menuVO.getParentId())) {
                return R.fail("不能修改上级为自己");
            }

            List<MenuTemplate> menuList = DataUtil.selectChildrenByMenu(menuVO.getId(), this.list());


            boolean match = menuList.stream().anyMatch(w -> w.getId().equals(menuVO.getParentId()));
            if (match) {
                return R.fail("上级菜单不能为自己的子级菜单");

            }
            //权限标识
            if (StrUtil.isNotBlank(menuVO.getPerm())) {
                Long count = this.count(QueryWrapper.create().eq(MenuTemplate::getPerm, menuVO.getPerm()).ne(MenuTemplate::getId, menuVO.getId()));
                if (count > 0) {
                    return R.fail("权限标识已存在");

                }
            }

            //路由路径
            if (StrUtil.isNotBlank(menuVO.getPath())) {
                Long count = this.count(QueryWrapper.create().eq(MenuTemplate::getPath, menuVO.getPath()).ne(MenuTemplate::getId, menuVO.getId()));
                if (count > 0) {
                    return R.fail("路由路径已存在");

                }
            }

            //组件路径
            if (StrUtil.isNotBlank(menuVO.getComponent())) {
                Long count = this.count(QueryWrapper.create().ne(MenuTemplate::getType, MenuTypeEnum.CATALOG.getValue())
                        .eq(MenuTemplate::getComponent, menuVO.getComponent())
                        .ne(MenuTemplate::getId, menuVO.getId()));
                if (count > 0) {
                    return R.fail("组件路径已存在");

                }
            }


            MenuTemplate menu = BeanUtil.copyProperties(menuVO, MenuTemplate.class, "type");
            menu.setType(menuVO.getType().getValue());

            if (menu.getType() == MenuTypeEnum.MENU.getValue().intValue()) {
                if (!StrUtil.startWith(menu.getPath(), "/")) {
                    return R.fail("路由路径[{}]非[/]开头", menu.getPath());
                }
            }

            this.updateById(menu);
            return R.success();
        } finally {
            TenantManager.restoreTenantCondition();
        }
    }

    /**
     * 删除菜单
     *
     * @param menuVO
     * @return
     */
    @Transactional
    @Override
    public R delete(MenuVO menuVO) {

        try {
            TenantManager.ignoreTenantCondition();
            List<MenuTemplate> menuList = DataUtil.selectChildrenByMenu(menuVO.getId(), this.list());


            Set<String> menuIdSet = menuList.stream().map(MenuTemplate::getId).collect(Collectors.toSet());
            this.removeByIds(menuIdSet);


            return R.success();
        } finally {
            TenantManager.restoreTenantCondition();
        }
    }
}

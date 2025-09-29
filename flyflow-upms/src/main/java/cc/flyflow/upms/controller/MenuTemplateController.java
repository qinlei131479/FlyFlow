package cc.flyflow.upms.controller;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.menu.RouteVO;
import cc.flyflow.upms.dto.request.menu.CreateMenuDto;
import cc.flyflow.upms.dto.request.menu.DelMenuDto;
import cc.flyflow.upms.dto.request.menu.EditMenuDto;
import cc.flyflow.upms.dto.response.menu.MenuTreeDto;
import cc.flyflow.upms.service.IMenuTemplateService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 菜单管理 前端控制器
 * </p>
 *
 * @author Vincent
 * @since 2023-06-10
 */
@RestController
@RequestMapping(value = {"menu-template"})
public class MenuTemplateController {

    @Resource
    private IMenuTemplateService menuService;

    /**
     * 菜单树形列表
     *
     * @return
     */
    @GetMapping("treeAll")
    public R<List<MenuTreeDto>> treeAll(String keywords, Integer status) {
        return menuService.treeAll(keywords, status);
    }

    /**
     * 创建菜单
     *
     * @param menuVO
     * @return
     */
    @PostMapping("create")
    public R<Object> create(@RequestBody CreateMenuDto menuVO) {
        return menuService.create(menuVO);
    }

    /**
     * 编辑菜单
     *
     * @param menuVO
     * @return
     */
    @PutMapping("edit")
    public R<Object> edit(@RequestBody EditMenuDto menuVO) {
        return menuService.edit(menuVO);
    }

    /**
     * 删除菜单
     *
     * @param menuVO
     * @return
     */
    @DeleteMapping("delete")
    public R<Object> delete(@RequestBody DelMenuDto menuVO) {
        return menuService.delete(menuVO);
    }

    /**
     * 路由列表
     *
     * @return
     */
    @GetMapping("routes")
    public R<List<RouteVO>> routes() {
        return menuService.routes();
    }
}

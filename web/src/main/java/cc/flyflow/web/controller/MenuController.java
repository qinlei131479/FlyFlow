package cc.flyflow.web.controller;

import cc.flyflow.biz.service.IMenuService;
import cc.flyflow.common.dto.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * <p>
 * 菜单管理 前端控制器
 * </p>
 *
 * @author Vincent
 * @since 2023-06-10
 */
@RestController
@RequestMapping(value = {"menu"})
public class MenuController {

    @Resource
    private IMenuService menuService;


    /**
     * 路由列表
     *
     * @return
     */
    @GetMapping("routes")
    public R routes() {
        return menuService.routes();
    }
    /**
     * 菜单树形列表
     *
     * @return
     */
    @GetMapping("treeAll")
    public R treeAll(String keywords,Integer status) {
        return menuService.treeAll(keywords, status);
    }

}

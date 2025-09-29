package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.menu.RouteVO;
import cc.flyflow.upms.dto.request.menu.CreateMenuDto;
import cc.flyflow.upms.dto.request.menu.DelMenuDto;
import cc.flyflow.upms.dto.request.menu.EditMenuDto;
import cc.flyflow.upms.dto.response.menu.MenuTreeDto;
import cc.flyflow.upms.entity.MenuTemplate;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * <p>
 * 菜单管理 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-10
 */
public interface IMenuTemplateService extends IService<MenuTemplate> {

    /**
     * 树形显示菜单
     *
     * @return
     */
    R<List<MenuTreeDto>> treeAll(String keywords, Integer status);


    /**
     * 创建菜单
     *
     * @param menuVO
     * @return
     */
    R<Object> create(CreateMenuDto menuVO);

    /**
     * 编辑菜单
     *
     * @param menuVO
     * @return
     */
    R<Object> edit(EditMenuDto menuVO);

    /**
     * 删除菜单
     *
     * @param menuVO
     * @return
     */
    R<Object> delete(DelMenuDto menuVO);

    /**
     * 路由列表
     *
     * @return
     */
    R<List<RouteVO>> routes();

}

package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.MenuTemplate;
import cc.flyflow.biz.vo.MenuVO;
import cc.flyflow.common.dto.R;
import com.baomidou.mybatisplus.extension.service.IService;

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
     * @return
     */
    R treeAll(String keywords,Integer status);

    /**
     * 复制新租户的菜单
     * @param roleId
     * @param tenantId
     * @return
     */
    R copyNewTenantMenu(String roleId,String tenantId);
    /**
     * 创建菜单
     * @param menuVO
     * @return
     */
    R create(MenuVO menuVO);

    /**
     * 编辑菜单
     * @param menuVO
     * @return
     */
    R edit(MenuVO menuVO);

    /**
     * 删除菜单
     * @param menuVO
     * @return
     */
    R delete(MenuVO menuVO);


}

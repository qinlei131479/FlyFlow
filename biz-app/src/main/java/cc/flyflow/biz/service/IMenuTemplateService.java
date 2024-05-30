package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.MenuTemplate;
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
     * 复制新租户的菜单
     * @param roleId
     * @param tenantId
     * @return
     */
    R copyNewTenantMenu(String roleId,String tenantId);

}

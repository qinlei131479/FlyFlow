package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.Tenant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.third.PageResultDto;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 租户管理
 * @author Vincent
 * @since 2023-06-10
 */
public interface ITenantService extends IService<Tenant> {
    /**
     * 查询列表
     *
     * @param pageDto
     * @return
     */
    R<PageResultDto<TenantDto>> queryList(cc.flyflow.common.dto.PageDto pageDto);
    /**
     * 将所有的最新菜单同步到所有的租户
     * @return
     */
    R syncMenuToAllTenant();

    /**
     * 创建租户
     * @param tenantDto
     * @return
     */
    R save(TenantDto tenantDto);

    /**
     * 修改租户
     * @param tenantDto
     * @return
     */
    R edit(TenantDto tenantDto);


}

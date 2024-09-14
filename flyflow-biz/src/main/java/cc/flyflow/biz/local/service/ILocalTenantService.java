package cc.flyflow.biz.local.service;

import cc.flyflow.biz.entity.Tenant;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.third.PageResultDto;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 租户管理
 * @author Vincent
 * @since 2023-06-10
 */
public interface ILocalTenantService extends IService<Tenant> {

    /**
     * 查询租户列表
     * @param pageQueryDto
     * @return
     */
    PageResultDto<cc.flyflow.common.dto.third.TenantDto> queryTenantList(PageQueryDto pageQueryDto);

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

package cc.flyflow.biz.service;

import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.third.PageResultDto;

/**
 * 租户管理
 * @author Vincent
 * @since 2023-06-10
 */
public interface ITenantBizService {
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




}

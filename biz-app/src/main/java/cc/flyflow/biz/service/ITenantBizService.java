package cc.flyflow.biz.service;

import cc.flyflow.common.dto.PageQueryDto;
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
     * @param pageQueryDto
     * @return
     */
    R<PageResultDto<TenantDto>> queryList(PageQueryDto pageQueryDto);
    /**
     * 将所有的最新菜单同步到所有的租户
     * @return
     */
    R syncMenuToAllTenant();


    /**
     * 同步菜单到指定租户
     *
     * @return
     */
    R syncMenuToTenant();

    /**
     * 删除指定租户的菜单
     * @return
     */
    R delMenu();

}

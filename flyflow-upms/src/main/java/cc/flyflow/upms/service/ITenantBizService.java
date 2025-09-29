package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TenantDto;
import cc.flyflow.outer.api.dto.third.PageResultDto;

/**
 * 租户管理
 *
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


}

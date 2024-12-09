package cc.flyflow.biz.service;

import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.third.PageResultDto;

import java.util.List;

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



}

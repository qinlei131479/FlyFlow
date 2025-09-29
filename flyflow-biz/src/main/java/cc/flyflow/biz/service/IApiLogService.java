package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ApiLog;
import cc.flyflow.biz.vo.apilog.ApiLogResultVo;
import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import com.mybatisflex.core.service.IService;

/**
 * <p>
 * api日志 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-07
 */
public interface IApiLogService extends IService<ApiLog> {

    /**
     * 查询日志列表
     *
     * @param pageQueryDto
     * @return
     */
    R<PageResultDto<ApiLogResultVo>> queryList(PageQueryDto pageQueryDto);


}

package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.convert.ApiLogConvert;
import cc.flyflow.biz.entity.ApiLog;
import cc.flyflow.biz.mapper.ApiLogMapper;
import cc.flyflow.biz.service.IApiLogService;
import cc.flyflow.biz.vo.apilog.ApiLogResultVo;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
public class ApiLogServiceImpl extends ServiceImpl<ApiLogMapper, ApiLog> implements IApiLogService {

    @Resource
    private ApiLogConvert apiLogConvert;

    /**
     * 查询日志列表
     *
     * @param pageQueryDto
     * @return
     */
    @Override
    public R<PageResultDto<ApiLogResultVo>> queryList(PageQueryDto pageQueryDto) {
        Page<ApiLog> page = this.queryChain().orderBy(ApiLog::getCreateTime, false).page(new Page<>(pageQueryDto.getPageNum(),
                pageQueryDto.getPageSize()));
        List<ApiLogResultVo> apiLogResultVoList = apiLogConvert.toDtoList(page.getRecords());

        if (CollUtil.isNotEmpty(apiLogResultVoList)) {
            Set<String> userIdList =
                    apiLogResultVoList.stream().map(ApiLog::getUserId).filter(StrUtil::isNotBlank).collect(Collectors.toSet());
            if (CollUtil.isNotEmpty(userIdList)) {
                Map<String, UserDto> stringUserDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(userIdList, null);
                for (ApiLogResultVo apiLogResultVo : apiLogResultVoList) {
                    if (CharSequenceUtil.isNotBlank(apiLogResultVo.getUserId())) {
                        UserDto userDto = stringUserDtoMap.get(apiLogResultVo.getUserId());
                        if (userDto != null) {
                            apiLogResultVo.setUserName(userDto.getName());
                        }
                    }
                }
            }
        }

        PageResultDto<ApiLogResultVo> pageResultDto = new PageResultDto<>();
        pageResultDto.setTotal(page.getTotalRow());
        pageResultDto.setRecords(apiLogResultVoList);
        return R.success(pageResultDto);
    }
}

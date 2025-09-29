package cc.flyflow.upms.service.impl;

import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TenantDto;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import cc.flyflow.upms.service.ILocalTenantService;
import cc.flyflow.upms.service.ITenantBizService;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.mybatisflex.core.tenant.TenantManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-02 09:54
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantBizServiceImpl implements ITenantBizService {


    private final ILocalTenantService localTenantService;

    /**
     * 查询列表
     *
     * @param pageQueryDto
     * @return
     */
    @Override
    public R<PageResultDto<TenantDto>> queryList(PageQueryDto pageQueryDto) {


        PageResultDto<cc.flyflow.outer.api.dto.third.TenantDto> tenantDtoPageResultDto =
                TenantManager.withoutTenantCondition(() -> localTenantService.queryTenantList(pageQueryDto));


        List<cc.flyflow.outer.api.dto.third.TenantDto> records = tenantDtoPageResultDto.getRecords();

        List<TenantDto> tenantDtoList = new ArrayList<>();
        if (CollUtil.isNotEmpty(records)) {
            records.forEach(item -> {
                TenantDto tenantDto = BeanUtil.copyProperties(item, TenantDto.class);
                tenantDtoList.add(tenantDto);
            });
        }
        PageResultDto<TenantDto> pageResultDto = new PageResultDto<>(tenantDtoPageResultDto.getTotal(), tenantDtoList);
        return R.success(pageResultDto);

    }


}

package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.local.service.ILocalTenantService;
import cc.flyflow.biz.service.ITenantBizService;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.mybatisflex.core.tenant.TenantManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
public class TenantBizServiceImpl implements ITenantBizService {


    @Autowired
    private ILocalTenantService localTenantService;

    /**
     * 查询列表
     *
     * @param pageQueryDto
     * @return
     */
    @Override
    public R<PageResultDto<TenantDto>> queryList(PageQueryDto pageQueryDto) {


            PageResultDto<cc.flyflow.common.dto.third.TenantDto> tenantDtoPageResultDto;
            try {
                TenantManager.ignoreTenantCondition();

                tenantDtoPageResultDto = localTenantService.queryTenantList(pageQueryDto);
            } finally {
                TenantManager.restoreTenantCondition();

            }
            List<cc.flyflow.common.dto.third.TenantDto> records = tenantDtoPageResultDto.getRecords();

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

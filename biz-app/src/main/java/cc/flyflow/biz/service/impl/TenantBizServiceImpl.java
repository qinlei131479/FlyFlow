package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.service.IMenuTemplateService;
import cc.flyflow.biz.service.ITenantBizService;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.PageDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-02 09:54
 */
@Slf4j
@Service
public class TenantBizServiceImpl  implements ITenantBizService {




    @Resource
    private IMenuTemplateService menuTemplateService;

    /**
     * 查询列表
     *
     * @param pageDto
     * @return
     */
    @Override
    public R<PageResultDto<TenantDto>> queryList(PageDto pageDto) {

        PageResultDto<cc.flyflow.common.dto.third.TenantDto> tenantDtoPageResultDto = ApiStrategyFactory.getStrategy().queryTenantList(pageDto);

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

    /**
     * 将所有的最新菜单同步到所有的租户
     *
     * @return
     */
    @Transactional
    @Override
    public R syncMenuToAllTenant() {
        int page=1;
        int count=50;
        while (true){
            List<cc.flyflow.common.dto.third.TenantDto> list =
                    ApiStrategyFactory.getStrategy().queryTenantList(new PageDto(page, count)).getRecords();
            if(list.isEmpty()){
                break;
            }
            for (cc.flyflow.common.dto.third.TenantDto tenantDto : list) {
                menuTemplateService.copyNewTenantMenu(FlyFlowConstant.Organization.ROOT_ROLE,tenantDto.getTenantId());
            }

            page++;
        }
        return R.success();
    }
}

package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.local.service.ILocalTenantService;
import cc.flyflow.biz.service.IMenuService;
import cc.flyflow.biz.service.IMenuTemplateService;
import cc.flyflow.biz.service.IRoleMenuService;
import cc.flyflow.biz.service.ITenantBizService;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
public class TenantBizServiceImpl implements ITenantBizService {


    @Autowired
    private ILocalTenantService localTenantService;
    @Resource
    private IMenuTemplateService menuTemplateService;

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

    /**
     * 将所有的最新菜单同步到所有的租户
     *
     * @return
     */
    @Transactional
    @Override
    public R syncMenuToAllTenant() {


            int page = 1;
            int count = 50;
            while (true) {
                List<cc.flyflow.common.dto.third.TenantDto> list;
                try {
                    TenantManager.ignoreTenantCondition();

                    list = localTenantService.queryTenantList(new PageQueryDto(page, count)).getRecords();
                } finally {
                    TenantManager.restoreTenantCondition();

                }
                if (list.isEmpty()) {
                    break;
                }
                for (cc.flyflow.common.dto.third.TenantDto tenantDto : list) {
                    menuTemplateService.copyNewTenantMenu(FlyFlowConstant.Organization.ROOT_ROLE, tenantDto.getTenantId());
                }

                page++;
            }
            return R.success();

    }

    /**
     * 同步菜单到指定租户
     *
     * @param rootRoleId
     * @return
     */
    @Override
    public R syncMenuToTenant() {


        menuTemplateService.copyNewTenantMenu(FlyFlowConstant.Organization.ROOT_ROLE, TenantUtil.get());

        return R.success();
    }

    /**
     * 删除指定租户的菜单
     *
     * @return
     */
    @Override
    public R delMenu() {
        IMenuService menuService = SpringUtil.getBean(IMenuService.class);
        IRoleMenuService roleMenuService = SpringUtil.getBean(IRoleMenuService.class);
        menuService.remove(QueryWrapper.create());
        roleMenuService.remove(QueryWrapper.create());
        return R.success();
    }
}

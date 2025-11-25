package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.TenantApi;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.third.TenantDto;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.upms.entity.Tenant;
import cc.flyflow.upms.entity.User;
import cc.flyflow.upms.service.ILocalTenantService;
import cc.flyflow.upms.service.ILocalUserService;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @className: TenantApiImpl
 * @author: xiaoge
 * @date: 2025/9/22 15:53
 * @Version: 1.0
 * @description:
 */
@Component
public class TenantApiImpl implements TenantApi {

    @Resource
    private ILocalTenantService localTenantService;

    /**
     * 根据手机号 获取用户所属的租户列表
     *
     * @param phone
     * @return
     */
    @Override
    public List<TenantDto> queryByPhone(String phone) {


        ILocalUserService localUserService = SpringUtil.getBean(ILocalUserService.class);

        List<TenantDto> tenantDtoList = new ArrayList<>();

        List<Tenant> tenantList = TenantManager.withoutTenantCondition(() -> localTenantService.list(QueryWrapper.create().eq(Tenant::getStatus,
                StatusEnum.ENABLE.getValue())));

        for (Tenant tenant : tenantList) {
            TenantUtil.setAndReverse(tenant.getTenantId(), () -> {
                Long count = localUserService

                        .count(QueryWrapper.create().eq(User::getPhone, phone)
                                .eq(User::getStatus, StatusEnum.ENABLE.getValue()));
                if (count > 0) {
                    TenantDto tenantDto = new TenantDto();
                    tenantDto.setTenantId(tenant.getTenantId());
                    tenantDto.setName(tenant.getName());
                    tenantDto.setStatus(tenant.getStatus());


                    tenantDtoList.add(tenantDto);
                }
            });


        }


        return tenantDtoList;
    }

    /**
     * 查询所有的租户id
     *
     * @return
     */
    @Override
    public List<String> queryAllTenantIdList() {
        return localTenantService.queryAllTenantIdList().getData();
    }

    /**
     * 获取租户信息
     *
     * @param tenantId
     * @return
     */
    @Override
    public TenantDto getTenant(String tenantId) {

        return TenantManager.withoutTenantCondition(() -> {

            Tenant tenant = localTenantService.getOne(QueryWrapper.create().eq(Tenant::getTenantId, tenantId));
            if (tenant == null) {
                return null;
            }
            TenantDto tenantDto = new TenantDto();
            tenantDto.setTenantId(tenant.getTenantId());
            tenantDto.setName(tenant.getName());
            tenantDto.setStatus(tenant.getStatus());

            return tenantDto;
        });
    }
}

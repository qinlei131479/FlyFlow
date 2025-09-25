package cc.flyflow.biz.innerapi;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.local.service.ILocalTenantService;
import cc.flyflow.inner.api.api.upms.TenantApi;
import cc.flyflow.inner.api.dto.response.LoginTenantDto;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @className: TenantApiImpl
 * @author: zhj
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
    public List<LoginTenantDto> queryByPhone(String phone) {

        List<cc.flyflow.common.dto.third.TenantDto> list =
                ApiStrategyFactory.getStrategy().queryUserTenantListByPhone(phone);

        List<LoginTenantDto> tenantDtoList = new ArrayList<>();

        for (cc.flyflow.common.dto.third.TenantDto tenant : list) {
            LoginTenantDto tenantDto = new LoginTenantDto();
            tenantDto.setTenantId(tenant.getTenantId());
            tenantDto.setName(tenant.getName());
            tenantDtoList.add(tenantDto);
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
}

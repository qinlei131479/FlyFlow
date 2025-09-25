package cc.flyflow.inner.api.api.upms;

import cc.flyflow.inner.api.dto.response.LoginTenantDto;

import java.util.List;

/**
 * @className: TenantApi
 * @author: zhj
 * @date: 2025/9/22 15:06
 * @Version: 1.0
 * @description:
 */
public interface TenantApi {
    /**
     * 根据手机号 获取用户所属的租户列表
     * @param phone
     * @return
     */
    List<LoginTenantDto> queryByPhone(String phone);

    /**
     * 查询所有的租户id
     * @return
     */
    List<String> queryAllTenantIdList();
}

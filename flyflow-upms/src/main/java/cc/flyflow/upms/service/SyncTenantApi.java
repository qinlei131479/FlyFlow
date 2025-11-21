package cc.flyflow.upms.service;

/**
 * 创建租户之后同步数据
 * @className: SyncTenatApi
 * @author: xiaoge
 * @date: 2025/11/21 21:35
 * @Version: 1.0
 * @description:
 */
public interface SyncTenantApi {

    void syncTenantData(String tenantId);

}

package cc.flyflow.common.sync.api.biz;

import cc.flyflow.common.dto.R;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/15 11:40
 */
public interface TenantSyncEventApi {
    /**
     * 新增租户授权了
     * @return
     */
    R auth(String tenantId,String tenantName,String adminId,Object params);

    /**
     * 租户取消授权了
     * @param tenantId
     * @return
     */
    R cancelAuth(String tenantId);

}

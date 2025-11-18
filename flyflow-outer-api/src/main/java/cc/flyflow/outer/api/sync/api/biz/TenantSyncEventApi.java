package cc.flyflow.outer.api.sync.api.biz;

import cc.flyflow.outer.api.dto.R;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/15 11:40
 */
public interface TenantSyncEventApi {
    /**
     * 新增租户授权了
     *
     * @return
     */
    R<Object> auth(String tenantId, String tenantName, String adminId, Object params);

    /**
     * 租户取消授权了
     *
     * @param tenantId
     * @return
     */
    R<Object> cancelAuth(String tenantId);

}

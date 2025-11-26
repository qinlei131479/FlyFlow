package cc.flyflow.inner.api.api.upms;

import cc.flyflow.outer.api.dto.R;

/**
 * @className: ExternalTenantConfigApi
 * @author: xiaoge
 * @date: 2025/9/28 22:43
 * @Version: 1.0
 * @description:
 */
public interface ExternalTenantConfigApi {

    /**
     * 查询外部任务接收人id
     *
     * @param tenantId       指定的租户id
     * @param targetTenantId
     * @return 人员id
     */
    R<String> getExternalTaskRecipientIdOfEnable(String tenantId, String targetTenantId);

}

package cc.flyflow.upms.innerapi;

import cc.flyflow.inner.api.api.upms.ExternalTenantConfigApi;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.service.IExternalTenantConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @className: ExternalTenantConfigApiImpl
 * @author: xiaoge
 * @date: 2025/9/28 22:43
 * @Version: 1.0
 * @description:
 */
@Component
@RequiredArgsConstructor
public class ExternalTenantConfigApiImpl implements ExternalTenantConfigApi {


    private final IExternalTenantConfigService externalTenantConfigService;

    /**
     * 查询外部任务接收人id
     *
     * @param tenantId       指定的租户id
     * @param targetTenantId
     * @return 人员id
     */
    @Override
    public R<String> getExternalTaskRecipientIdOfEnable(String tenantId, String targetTenantId) {
        return externalTenantConfigService.getExternalTaskRecipientIdOfEnable(tenantId, targetTenantId);
    }
}

package cc.flyflow.upms.dto.request.externaltenant;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @className: CreateExternalTenantConfigDto
 * @author: xiaoge
 * @date: 2025/6/25 14:19
 * @Version: 1.0
 * @description:
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UpdateExternalTenantConfigParam extends CreateExternalTenantConfigParam {
    private String id;


}

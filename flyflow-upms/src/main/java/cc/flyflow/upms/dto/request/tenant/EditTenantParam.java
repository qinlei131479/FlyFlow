package cc.flyflow.upms.dto.request.tenant;

import lombok.Data;

/**
 * @className: EditTenantParam
 * @author: xiaoge
 * @date: 2025/9/29 11:20
 * @Version: 1.0
 * @description:
 */
@Data
public class EditTenantParam {

    private String tenantId;

    private Integer status;
}

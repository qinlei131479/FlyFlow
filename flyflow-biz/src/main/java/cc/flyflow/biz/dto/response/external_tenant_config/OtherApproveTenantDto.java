package cc.flyflow.biz.dto.response.external_tenant_config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 查询其他租户的返回值对象
 *
 * @className: TenantDto
 * @author: zhj
 * @date: 2025/6/22 3:29
 * @Version: 1.0
 * @description: 查询其他租户的返回值对象
 */
@Schema(description = "查询其他租户的返回值对象: 查询其他租户的返回值对象")
@Data
public class OtherApproveTenantDto {
    /**
     * 租户id
     */
    @Schema(description = "租户id")
    private String tenantId;
    /**
     * 租户名称
     */
    @Schema(description = "租户名称")
    private String name;
}

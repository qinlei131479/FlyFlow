package cc.flyflow.inner.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登录的时候 查询租户列表
 *
 * @className: LoginTenantDto
 * @author: xiaoge
 * @date: 2025/9/22 15:39
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class LoginTenantDto {
    /**
     * 租户id
     */

    @Schema(description = "租户id")
    private String tenantId;
    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;
}

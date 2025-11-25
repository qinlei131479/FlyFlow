package cc.flyflow.upms.dto.request.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/10/21 16:19
 */
@Data
public class CreateRoleParam {
    /**
     * 角色名字
     */

    @Schema(description = "角色名字")
    private String name;


    /**
     * 角色唯一编码
     */

    @Schema(description = "角色唯一编码")
    private String key;
    /**
     * 角色状态 1正常2禁用
     */

    @Schema(description = "角色状态 1正常2禁用")
    private Integer status;
    /**
     * 租户id
     */
    private String tenantId;

}

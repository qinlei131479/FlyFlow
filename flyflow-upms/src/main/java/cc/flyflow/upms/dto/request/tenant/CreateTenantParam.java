package cc.flyflow.upms.dto.request.tenant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/5/30 9:36
 */
@Schema(description = ": TODO")
@Data
public class CreateTenantParam {

    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;

    /**
     * 管理员名称
     */
    @Schema(description = "管理员名称")
    private String adminName;
    /**
     * 管理员手机号
     */
    @Schema(description = "管理员手机号")
    private String adminPhone;
    /**
     * 管理员密码
     */
    @Schema(description = "管理员密码")
    private String adminPassword;

    private Integer status;


}

package cc.flyflow.biz.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 租户
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 租户 </p>")
@Getter
@Setter
@Accessors(chain = true)
public class Tenant extends BaseEntity {


    /**
     * 名称
     */
    @Schema(description = "名称")
    @com.mybatisflex.annotation.Column("name_col")
    private String name;


    /**
     * 管理员id
     */
    @Schema(description = "管理员id")
    @com.mybatisflex.annotation.Column("admin_id_col")
    private String adminId;
    @Schema(hidden = true)
    @com.mybatisflex.annotation.Column("admin_name_col")
    private String adminName;


    @Schema(hidden = true)
    @com.mybatisflex.annotation.Column("status_col")
    private Integer status;
    /**
     * 管理员手机号
     */
    @Schema(description = "管理员手机号")
    @com.mybatisflex.annotation.Column("admin_phone_col")
    private String adminPhone;
}

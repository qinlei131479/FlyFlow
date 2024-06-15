package cc.flyflow.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/5/30 9:36
 */
@Schema(description = ": TODO")
@Data
public class TenantDto {


    @Schema(hidden = true)
    private String id;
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


    /**
     * 管理员id
     */
    @Schema(description = "管理员id")
    private String adminId;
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


    @Schema(hidden = true)
    private Integer status;
    /**
     * 创建时间
     */

    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */

    @Schema(description = "更新时间")
    private Date updateTime;

}

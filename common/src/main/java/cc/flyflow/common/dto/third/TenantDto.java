package cc.flyflow.common.dto.third;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/8 5:17
 */
@Data
public class TenantDto {

    private String tenantId;

    private String name;

    private Integer status;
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

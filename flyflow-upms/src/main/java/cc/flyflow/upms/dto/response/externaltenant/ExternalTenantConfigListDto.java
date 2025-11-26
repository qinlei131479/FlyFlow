package cc.flyflow.upms.dto.response.externaltenant;

import cc.flyflow.outer.api.constants.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 外部对接配置列表返回值对象
 *
 * @className: CreateExternalTenantConfigDto
 * @author: xiaoge
 * @date: 2025/6/25 14:19
 * @Version: 1.0
 * @description:
 */
@Schema(description = "外部对接配置列表返回值对象:")
@Data
public class ExternalTenantConfigListDto {
    /**
     * id
     */
    @Schema(description = "id")
    private String id;

    /**
     * 外部租户名称
     */
    @Schema(description = "外部租户名称")
    private String externalTenantName;


    /**
     * 1启用0禁用
     * 状态 {@link StatusEnum}
     */
    @Schema(description = "1启用0禁用 状态 {@link cc.flyflow.common.constants.StatusEnum}")
    private Integer status;
    /**
     * 外部任务对接人名称
     */
    @Schema(description = "外部任务对接人名称")
    private String taskRecipientName;


}

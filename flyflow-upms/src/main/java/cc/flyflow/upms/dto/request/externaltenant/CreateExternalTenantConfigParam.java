package cc.flyflow.upms.dto.request.externaltenant;

import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.form.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @className: CreateExternalTenantConfigDto
 * @author: xiaoge
 * @date: 2025/6/25 14:19
 * @Version: 1.0
 * @description:
 */
@Schema(description = ":")
@Data
public class CreateExternalTenantConfigParam {
    /**
     * 外部租户id
     */
    @Schema(description = "外部租户id")
    private String externalTenantId;


    /**
     * 1启用0禁用
     * 状态 {@link StatusEnum}
     */
    @Schema(description = "1启用0禁用 状态 {@link cc.flyflow.outer.api.constants.StatusEnum}")
    private Integer status;

    /**
     * 外部任务对接人信息
     */
    @Schema(description = "外部任务对接人信息")
    private List<NodeUser> taskRecipientInfo;

}

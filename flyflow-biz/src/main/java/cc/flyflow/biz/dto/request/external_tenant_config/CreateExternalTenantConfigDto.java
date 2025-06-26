package cc.flyflow.biz.dto.request.external_tenant_config;

import cc.flyflow.common.dto.flow.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @className: CreateExternalTenantConfigDto
 * @author: zhj
 * @date: 2025/6/25 14:19
 * @Version: 1.0
 * @description:
 */
@Data
public class CreateExternalTenantConfigDto {
    /**
     * 外部租户id
     */
    @Schema(description = "外部租户id")
    private String externalTenantId;


    /**
     * 1启用0禁用
     * 状态 {@link cc.flyflow.common.constants.StatusEnum}
     */
    @Schema(hidden = true)
    private Integer status;

    /**
     * 外部任务对接人信息
     */
    private List<NodeUser> taskRecipientInfo;

}

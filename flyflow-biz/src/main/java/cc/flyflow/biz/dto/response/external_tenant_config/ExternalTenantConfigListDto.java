package cc.flyflow.biz.dto.response.external_tenant_config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 外部对接配置列表返回值对象
 * @className: CreateExternalTenantConfigDto
 * @author: zhj
 * @date: 2025/6/25 14:19
 * @Version: 1.0
 * @description:
 */
@Data
public class ExternalTenantConfigListDto {
    /**
     * id
     */
    private String id;

    /**
     * 外部租户名称
     */
    private String externalTenantName;


    /**
     * 1启用0禁用
     * 状态 {@link cc.flyflow.common.constants.StatusEnum}
     */
    @Schema(hidden = true)
    private Integer status;
    /**
     * 外部任务对接人名称
     */
    private String taskRecipientName;



}

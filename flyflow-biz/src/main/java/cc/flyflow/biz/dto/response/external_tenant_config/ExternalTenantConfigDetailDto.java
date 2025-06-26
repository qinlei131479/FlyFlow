package cc.flyflow.biz.dto.response.external_tenant_config;

import cc.flyflow.common.dto.flow.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 外部对接配置列表返回值对象
 * @className: CreateExternalTenantConfigDto
 * @author: zhj
 * @date: 2025/6/25 14:19
 * @Version: 1.0
 * @description:
 */
@Data
public class ExternalTenantConfigDetailDto {
    /**
     * id
     */
    private String id;

    /**
     * 外部租戶id
     */
    private String externalTenantId;


    /**
     * 1启用0禁用
     * 状态 {@link cc.flyflow.common.constants.StatusEnum}
     */
    @Schema(hidden = true)
    private Integer status;
    /**
     * 外部任务对接人
     */
    private List<NodeUser> taskRecipientInfo;



}

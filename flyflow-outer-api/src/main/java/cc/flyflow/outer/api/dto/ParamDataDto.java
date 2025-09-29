package cc.flyflow.outer.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Schema
@Data
public class ParamDataDto {
    /**
     * 流程id
     */

    @Schema(description = "流程id")
    private String paramGroupKey;
    /**
     * 节点id
     */

    @Schema(description = "节点id")
    private String paramKey;
    /**
     * 数据
     */

    @Schema(description = "数据")
    private String data;
    /**
     * 租户id
     */

    @Schema(description = "租户id")
    private String tenantId;

}

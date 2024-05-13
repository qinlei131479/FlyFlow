package cc.flyflow.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Schema
@Data
public class ProcessDto {

    /**
     * 唯一性id
     */

    @Schema(description = "唯一性id")
    private String uniqueId;
    /**
     * 设置项
     */

    @Schema(description = "设置项")
    private String settings;

    /**
     * 表单设置内容
     */

    @Schema(description = "表单设置内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String formItems;
}

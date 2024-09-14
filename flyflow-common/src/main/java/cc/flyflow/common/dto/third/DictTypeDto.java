package cc.flyflow.common.dto.third;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 字典类型
 */
@Data
public class DictTypeDto {

    /**
     * 类型名称
     */
    @Schema(description = "类型名称")
    private String name;

    /**
     * 类型编码
     */
    @Schema(description = "类型编码")
    private String code;

    /**
     * 状态(0:正常;1:禁用)
     */
    @Schema(description = "状态(0:正常;1:禁用)")
    private Integer status;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
    /**
     * 数据类型 普通列表list  树形tree
     */
    @Schema(description = "数据类型 普通列表list  树形tree")
    private String dataType;
}

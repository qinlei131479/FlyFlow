package cc.flyflow.upms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 对象
 */

@Schema(description = "对象")
@Data
public class UserFieldParamVO {

    /**
     * 字段名
     */

    @Schema(description = "字段名")
    private String name;


    /**
     * 字段类型
     */

    @Schema(description = "字段类型")
    private String type;

    /**
     * 是否必填
     */

    @Schema(description = "是否必填")
    private Boolean required;

    /**
     * 配置json字符串
     */

    @Schema(description = "配置json字符串")
    private String props;
    /**
     * 字段唯一key
     */

    @Schema(description = "字段唯一key")
    private String key;
}

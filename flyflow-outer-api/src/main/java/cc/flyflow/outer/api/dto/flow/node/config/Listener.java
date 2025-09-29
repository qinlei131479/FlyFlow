package cc.flyflow.outer.api.dto.flow.node.config;

import cc.flyflow.outer.api.dto.flow.HttpSetting;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 监听器
 */
@Schema(description = "监听器")
@Data
public class Listener {
    /**
     * 创建
     */

    @Schema(description = "创建")
    private HttpSetting create;
    /**
     * 指派人
     */

    @Schema(description = "指派人")
    private HttpSetting assign;
    /**
     *  完成
     */

    @Schema(description = "完成")
    private HttpSetting complete;
    /**
     * 执行人改变
     */

    @Schema(description = "执行人改变")
    private HttpSetting change;

}

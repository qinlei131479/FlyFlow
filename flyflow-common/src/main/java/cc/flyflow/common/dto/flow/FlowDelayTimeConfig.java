package cc.flyflow.common.dto.flow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 工作流中 延迟时间配置对象
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/1/17 23:56
 */
@Data
public class FlowDelayTimeConfig {

    private Boolean enable;

    @Schema(hidden = true)
    private Object value;
    /**
     * true:延迟时间  false：表示具体时间
     */

    @Schema(description = "true:延迟时间  false：表示具体时间")
    private Boolean mode;
    /**
     * 延迟单位
     */

    @Schema(description = "延迟单位")
    private String delayUnit;
}

package cc.flyflow.inner.api.dto.node;

import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.inner.api.dto.node.config.ExceptionHandlerConfig;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@JsonTypeName("6")
@Data
public class TriggerNode extends Node {

    /**
     * 触发器或者异步触发器 http配置
     */
    @Schema(description = "触发器或者异步触发器 http配置")
    private HttpSetting httpSetting;

    //配置异常
    private ExceptionHandlerConfig exceptionHandler;


}

package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.ExceptionHandlerConfig;
import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.Node;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@Schema(description = ": TODO")
@JsonTypeName("6")
@Data
public class TriggerNode extends Node {
    private static final long serialVersionUID = 1L;
    /**
     * 触发器或者异步触发器 http配置
     */
    @Schema(description = "触发器或者异步触发器 http配置")
    private HttpSetting httpSetting;

    //配置异常
    private ExceptionHandlerConfig exceptionHandler;
}

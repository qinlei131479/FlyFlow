package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.Node;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@JsonTypeName("6")
@Data
public class TriggerNode extends Node {
    /**
     * 触发器或者异步触发器 http配置
     */
    @ApiModelProperty("触发器或者异步触发器 http配置")
    private HttpSetting httpSetting;
}

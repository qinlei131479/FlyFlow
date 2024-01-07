package com.cxygzl.common.dto.flow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 监听器
 */
@ApiModel(description = "监听器")
@Data
public class Listener {
    /**
     * 创建
     */
    @ApiModelProperty("创建")
    private HttpSetting create;
    /**
     * 指派人
     */
    @ApiModelProperty("指派人")
    private HttpSetting assign;
    /**
     *  完成
     */
    @ApiModelProperty("完成")
    private HttpSetting complete;
    /**
     * 执行人改变
     */
    @ApiModelProperty("执行人改变")
    private HttpSetting change;

}

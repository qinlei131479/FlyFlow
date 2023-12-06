package com.cxygzl.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class ProcessNodeDataDto {
    /**
     * 流程id
     */
    @ApiModelProperty(value = "流程id", position = 1)
    private String flowId;
    /**
     * 节点id
     */
    @ApiModelProperty(value = "节点id", position = 2)
    private String nodeId;
    /**
     * 数据
     */
    @ApiModelProperty(value = "数据", position = 3)
    private String data;

}

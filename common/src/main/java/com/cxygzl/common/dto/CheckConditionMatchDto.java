package com.cxygzl.common.dto;

import com.cxygzl.common.dto.flow.Node;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

@ApiModel
@Data
public class CheckConditionMatchDto {
    /**
     * 节点条件
     */
    @ApiModelProperty(value = "节点条件", position = 1)
    private Node node;
    /**
     * 参数
     */
    @ApiModelProperty(value = "参数", position = 2)
    private Map<String,Object> paramMap;

}

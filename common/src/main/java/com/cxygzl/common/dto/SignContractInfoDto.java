package com.cxygzl.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@ApiModel
@Data
public class SignContractInfoDto {
    /**
     * 地址
     */
    @ApiModelProperty(value = "地址", position = 1)
    private String url;
    /**
     * 结果
     */
    @ApiModelProperty(value = "结果", position = 2)
    private Boolean result;
    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间", position = 3)
    private Date finishTime;
    /**
     * 顺序
     */
    @ApiModelProperty(value = "顺序", position = 4)
    private Integer index;

}

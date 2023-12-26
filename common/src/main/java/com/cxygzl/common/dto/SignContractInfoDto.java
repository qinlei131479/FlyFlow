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
    @ApiModelProperty("地址")
    private String url;
    /**
     * 结果
     */
    @ApiModelProperty("结果")
    private Boolean result;
    /**
     * 结束时间
     */
    @ApiModelProperty("结束时间")
    private Date finishTime;
    /**
     * 顺序
     */
    @ApiModelProperty("顺序")
    private Integer index;
    /**
     * 是否可以拒绝
     */
    @ApiModelProperty("是否可以拒绝")
    private Boolean refuseAble;
}

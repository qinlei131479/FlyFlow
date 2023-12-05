package com.cxygzl.biz.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 前端版本对象
 * @author Huijun Zhao
 * @description
 * @date 2023-10-20 16:39
 */
@Data
@ApiModel(value = "前端版本对象",description = "描述")
public class WebVersionVO {

    @ApiModelProperty(value = "版本号",required = true)
    private String versionNo;

}

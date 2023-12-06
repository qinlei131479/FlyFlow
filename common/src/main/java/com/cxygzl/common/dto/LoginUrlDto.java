package com.cxygzl.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@ApiModel
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginUrlDto {
    /**
     * 是否是内部地址  如果是内部地址，如下url类似于 /page/a 否则就是完整的http请求
     */
    @ApiModelProperty(value = "是否是内部地址  如果是内部地址，如下url类似于 /page/a 否则就是完整的http请求", position = 1)
    private Boolean innerUrl;
    /**
     * 登录地址
     */
    @ApiModelProperty(value = "登录地址", position = 2)
    private String url;

}

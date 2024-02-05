package com.cxygzl.common.dto.flow;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * 富文本
 * @author Huijun Zhao
 * @description
 * @date 2023-07-28 10:36
 */
@ApiModel(description = "上传的文件对象")
@Data
public class RichTextValue {
    private String html;
    private String text;

}

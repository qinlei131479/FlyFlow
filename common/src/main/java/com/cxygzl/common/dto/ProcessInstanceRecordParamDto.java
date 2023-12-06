package com.cxygzl.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 流程记录
 * </p>
 *
 * @author Vincent
 * @since 2023-05-07
 */
@ApiModel(description = "<p> 流程记录 </p>")
@Getter
@Setter
public class ProcessInstanceRecordParamDto {


    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id", position = 1)
    private String userId;


    /**
     * 流程id
     */
    @ApiModelProperty(value = "流程id", position = 2)
    private String flowId;

    /**
     * 流程实例id
     */
    @ApiModelProperty(value = "流程实例id", position = 3)
    private String processInstanceId;
    /**
     * 流程实例业务key
     */
    @ApiModelProperty(value = "流程实例业务key", position = 4)
    private String processInstanceBizKey;
    /**
     * 业务编码
     */
    @ApiModelProperty(value = "业务编码", position = 5)
    private String processInstanceBizCode;

    @ApiModelProperty(hidden = true)
    private String parentProcessInstanceId;

    /**
     * 表单数据
     */
    @ApiModelProperty(value = "表单数据", position = 7)
    private String formData;

}

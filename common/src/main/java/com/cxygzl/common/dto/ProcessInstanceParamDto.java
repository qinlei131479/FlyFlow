package com.cxygzl.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程实例参数对象
 */
@ApiModel(description = "流程实例参数对象")
@Data
public class ProcessInstanceParamDto {
    /**
     * 流程id
     */
    @ApiModelProperty(value = "流程id", position = 1)
    private String flowId;
    /**
     * 业务key
     */
    @ApiModelProperty(value = "业务key", position = 2)
    private String bizKey;
    /**
     * 参数集合
     */
    @ApiModelProperty(value = "参数集合", position = 3)
    private Map<String,Object> paramMap=new HashMap<>();
    /**
     * 发起人
     */
    @ApiModelProperty(value = "发起人", position = 4)
    private String startUserId;
    /**
     * 实例id
     */
    @ApiModelProperty(value = "实例id", position = 5)
    private String processInstanceId;
    /**
     * 是否撤销
     */
    @ApiModelProperty(value = "是否撤销", position = 6)
    private Boolean cancel;
    /**
     * 结果
     */
    @ApiModelProperty(value = "结果", position = 7)
    private Integer result;
    /**
     * 原因
     */
    @ApiModelProperty(value = "原因", position = 8)
    private String reason;
    /**
     * 流程实例id集合
     */
    @ApiModelProperty(value = "流程实例id集合", position = 9)
    private List<String> processInstanceIdList;

}

package com.cxygzl.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 流程节点记录-执行人
 */
@ApiModel(description = "流程节点记录-执行人")
@Data
public class ProcessInstanceAssignUserRecordParamDto {


    /**
     * 流程id
     */
    @ApiModelProperty(value = "流程id", position = 1)
    private String flowId;

    /**
     * 流程实例id
     */
    @ApiModelProperty(value = "流程实例id", position = 2)
    private String processInstanceId;



    /**
     * 表单数据
     */
    @ApiModelProperty(value = "表单数据", position = 3)
    private String data;
    /**
     * 流程本地数据
     */
    @ApiModelProperty(value = "流程本地数据", position = 4)
    private String localData;
    /**
     * 节点id
     */
    @ApiModelProperty(value = "节点id", position = 5)
    private String nodeId;

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id", position = 6)
    private String userId;
    /**
     * 执行id
     */
    @ApiModelProperty(value = "执行id", position = 7)
    private String executionId;
    /**
     * 任务id
     */
    @ApiModelProperty(value = "任务id", position = 8)
    private String taskId;
    /**
     * 节点名称
     */
    @ApiModelProperty(value = "节点名称", position = 9)
    private String nodeName;
    /**
     * 流程唯一id
     */
    @ApiModelProperty(value = "流程唯一id", position = 10)
    private String flowUniqueId;
    /**
     * 任务类型
     */
    @ApiModelProperty(value = "任务类型", position = 11)
    private String taskType;



}

package com.cxygzl.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 流程节点记录
 */
@ApiModel(description = "流程节点记录")
@Data
public class ProcessInstanceNodeRecordParamDto {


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
     * 跳转标识
     */
    @ApiModelProperty(value = "跳转标识", position = 4)
    private String flowUniqueId;
    /**
     * 节点id
     */
    @ApiModelProperty(value = "节点id", position = 5)
    private String nodeId;

    /**
     * 上级节点id
     */
    @ApiModelProperty(value = "上级节点id", position = 6)
    private String parentNodeId;


    /**
     * 节点类型
     */
    @ApiModelProperty(value = "节点类型", position = 7)
    private Integer nodeType;

    /**
     * 节点名字
     */
    @ApiModelProperty(value = "节点名字", position = 8)
    private String nodeName;
    /**
     * 执行id
     */
    @ApiModelProperty(value = "执行id", position = 9)
    private String executionId;
    /**
     * 子级执行id
     */
    @ApiModelProperty(value = "子级执行id", position = 10)
    private List<String> childExecutionId;



}

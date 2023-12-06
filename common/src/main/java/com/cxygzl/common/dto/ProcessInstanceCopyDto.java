package com.cxygzl.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
@ApiModel
@Data
public class ProcessInstanceCopyDto {



    /**
     * 当前节点时间
     */
    @ApiModelProperty(value = "当前节点时间", position = 1)
    @JsonFormat( timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    private Date nodeTime;

    /**
     * 发起人
     */
    @ApiModelProperty(value = "发起人", position = 2)
    private String startUserId;

    /**
     * 流程id
     */
    @ApiModelProperty(value = "流程id", position = 3)
    private String flowId;

    /**
     * 实例id
     */
    @ApiModelProperty(value = "实例id", position = 4)
    private String processInstanceId;

    /**
     * 节点id
     */
    @ApiModelProperty(value = "节点id", position = 5)
    private String nodeId;


    /**
     * 节点 名称
     */
    @ApiModelProperty(value = "节点 名称", position = 6)
    private String nodeName;

    /**
     * 表单数据
     */
    @ApiModelProperty(value = "表单数据", position = 7)
    private String formData;

    /**
     * 抄送人id
     */
    @ApiModelProperty(value = "抄送人id", position = 8)
    private String userId;
}

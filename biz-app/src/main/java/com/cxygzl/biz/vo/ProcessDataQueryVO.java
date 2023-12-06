package com.cxygzl.biz.vo;

import com.cxygzl.common.dto.PageDto;
import com.cxygzl.common.dto.flow.NodeUser;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 流程数据参数对象
 */
@ApiModel(description = "流程数据参数对象")
@Data
public class ProcessDataQueryVO extends PageDto {


    /**
     * 流程id
     */
    @ApiModelProperty(value = "流程id", position = 1)
    private String flowId;
    /**
     * 流程编码
     */
    @ApiModelProperty(value = "流程编码", position = 2)
    private String processBizCode;
    /**
     * 流程id集合
     */
    @ApiModelProperty(value = "流程id集合", position = 3)
    private List<String> flowIdList;
    /**
     * 流程结束时间 开始-结束
     */
    @ApiModelProperty(value = "流程结束时间 开始-结束", position = 4)
    private List<String> finishTime;
    /**
     * 流程发起时间  开始结束
     */
    @ApiModelProperty(value = "流程发起时间  开始结束", position = 5)
    private List<String> startTime;
    /**
     * 发起人集合
     */
    @ApiModelProperty(value = "发起人集合", position = 6)
    private List<NodeUser> starterList;
    /**
     * 流程状态 {@link com.cxygzl.biz.constants.NodeStatusEnum}
     */
    @ApiModelProperty(value = "流程状态 {@link com.cxygzl.biz.constants.NodeStatusEnum}", position = 7)
    private Integer status;


}

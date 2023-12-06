package com.cxygzl.biz.vo;

import com.cxygzl.biz.entity.Process;
import com.cxygzl.common.dto.flow.NodeUser;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 流程对象
 */
@ApiModel(description = "流程对象")
@Data
public class ProcessVO extends Process {
    /**
     * 需要发起人选择的节点id
     */
    @ApiModelProperty(value = "需要发起人选择的节点id", position = 1)
    private List<String> selectUserNodeId;
    /**
     * 发起人范围
     */
    @ApiModelProperty(value = "发起人范围", position = 2)
    private List<NodeUser> rangeList;
    /**
     * 变量参数集合
     */
    @ApiModelProperty(value = "变量参数集合", position = 3)
    private Map<String, Object> variableMap;
}

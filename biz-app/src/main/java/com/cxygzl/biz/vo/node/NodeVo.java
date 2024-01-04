package com.cxygzl.biz.vo.node;

import com.cxygzl.biz.vo.ProcessFormatNodeApproveDescVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 流程节点显示对象
 */
@ApiModel(description = "流程节点显示对象")
@Data
public class NodeVo {
    /**
     * 节点id
     */
    @ApiModelProperty(value = "节点id", position = 1)
    private String id;

    /**
     * 用户列表
     */
    @ApiModelProperty(value = "用户列表", position = 2)
    private List<NodeFormatUserVo> userVoList;

    /**
     * 显示
     */
    @ApiModelProperty(value = "显示", position = 3)
    private String placeholder;
    /**
     * 状态 1进行中2已完成3已撤销0未开始 {@link com.cxygzl.biz.constants.ProcessInstanceNodeRecordStatusEnum}
     */
    @ApiModelProperty(value = "状态 1进行中2已完成3已撤销0未开始 {@link com.cxygzl.biz.constants.ProcessInstanceNodeRecordStatusEnum}", position = 4)
    private Integer status;


    /**
     * 节点名称
     */
    @ApiModelProperty(value = "节点名称", position = 5)
    private String name;
    /**
     * 节点类型
     */
    @ApiModelProperty(value = "节点类型", position = 6)
    private Integer type;
    /**
     * 发起人选择用户
     */
    @ApiModelProperty(value = "发起人选择用户", position = 7)
    private Boolean selectUser;
    /**
     * 是否多选
     */
    @ApiModelProperty(value = "是否多选", position = 8)
    private Boolean multiple;
    /**
     * 子级列表
     */
    @ApiModelProperty(value = "子级列表", position = 9)
    private List<NodeVo> children;
    /**
     * 分支列表
     */
    @ApiModelProperty(value = "分支列表", position = 10)
    private List<NodeVo> branch;
    /**
     * 显示时间
     */
    @ApiModelProperty(value = "显示时间", position = 11)
    private String showTimeStr;

    /**
     * 评论列表
     */
    @ApiModelProperty(value = "评论列表", position = 12)
    private List<ProcessFormatNodeApproveDescVo> approveDescList;

}

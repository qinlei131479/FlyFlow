package com.cxygzl.common.dto;

import cn.hutool.core.lang.Dict;
import com.cxygzl.common.dto.flow.UploadValue;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 任务对象
 */
@ApiModel(description = "任务对象")
@Data
public class TaskDto {
    /**
     * 流程id
     */
    @ApiModelProperty(value = "流程id", position = 1)
    private String flowId;

    /**
     * 文件列表
     */
    @ApiModelProperty(value = "文件列表", position = 2)
    private List<UploadValue> fileList;
    /**
     * 参数集合
     */
    @ApiModelProperty(value = "参数集合", position = 3)
    private Map<String,Object> paramMap;
    /**
     *  表单值显示
     */
    @ApiModelProperty(value = "表单值显示", position = 4)
    private List<Dict> formValueShowList;

    /**
     * 实例id
     */
    @ApiModelProperty(value = "实例id", position = 5)
    private String processInstanceId;
    /**
     * 执行id
     */
    @ApiModelProperty(value = "执行id", position = 6)
    private String executionId;
    /**
     * 耗时
     */
    @ApiModelProperty(value = "耗时", position = 7)
    private Long durationInMillis;
    /**
     * 任务id
     */
    @ApiModelProperty(value = "任务id", position = 8)
    private String taskId;
    /**
     * 执行人
     */
    @ApiModelProperty(value = "执行人", position = 9)
    private String assign;
    /**
     * 任务名称
     */
    @ApiModelProperty(value = "任务名称", position = 10)
    private String taskName;
    /**
     * 节点id
     */
    @ApiModelProperty(value = "节点id", position = 11)
    private String nodeId;
    /**
     * 任务创建时间
     */
    @ApiModelProperty(value = "任务创建时间", position = 12)
    private Date taskCreateTime;
    /**
     * 任务结束时间
     */
    @ApiModelProperty(value = "任务结束时间", position = 13)
    private Date taskEndTime;
    /**
     * 流程组名字
     */
    @ApiModelProperty(value = "流程组名字", position = 14)
    private String groupName;
    /**
     * 发起人id
     */
    @ApiModelProperty(value = "发起人id", position = 15)
    private String rootUserId;
    /**
     * 发起人名字
     */
    @ApiModelProperty(value = "发起人名字", position = 16)
    private String rootUserName;
    /**
     * 发起人头像
     */
    @ApiModelProperty(value = "发起人头像", position = 17)
    private String rootUserAvatarUrl;
    /**
     * 节点类型
     */
    @ApiModelProperty(value = "节点类型", position = 18)
    private Integer nodeType;
    /**
     * 发起时间
     */
    @ApiModelProperty(value = "发起时间", position = 19)
    private Date startTime;
    /**
     * 流程实例业务编码
     */
    @ApiModelProperty(value = "流程实例业务编码", position = 20)
    private String processInstanceBizCode;
    /**
     * 流程名称
     */
    @ApiModelProperty(value = "流程名称", position = 21)
    private String processName;
    /**
     * 是否是子流程发起人任务
     */
    @ApiModelProperty(value = "是否是子流程发起人任务", position = 22)
    private Boolean subProcessStarterTask;
    /**
     * 需要发起人选择的节点id
     */
    @ApiModelProperty(value = "需要发起人选择的节点id", position = 23)
    private List<String> selectUserNodeId;
    /**
     * 流程结果 {@link com.cxygzl.common.constants.ApproveResultEnum}
     */
    @ApiModelProperty(value = "流程结果 {@link com.cxygzl.common.constants.ApproveResultEnum}", position = 24)
    private Integer processInstanceResult;
    /**
     * 用户名字
     */
    @ApiModelProperty(value = "用户名字", position = 25)
    private String userName;
    /**
     * 是否可以拒绝
     */
    @ApiModelProperty(value = "是否可以拒绝", position = 26)
    private Boolean refuseAble;
    /**
     * 流程唯一id
     */
    @ApiModelProperty(value = "流程唯一id", position = 27)
    private String flowUniqueId;

}

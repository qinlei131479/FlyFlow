package com.cxygzl.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 流程记录
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("`process_instance_record`")
public class ProcessInstanceRecord  extends BaseEntity {



    /**
     * 流程名字
     */
    @ApiModelProperty(value = "流程名字", position = 4)
    @TableField("`name`")
    private String name;

    /**
     * 头像
     */
    @ApiModelProperty(value = "头像", position = 5)
    @TableField("`logo`")
    private String logo;

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id", position = 6)
    @TableField("`user_id`")
    private String userId;


    /**
     * 流程id
     */
    @ApiModelProperty(value = "流程id", position = 7)
    @TableField("`flow_id`")
    private String flowId;

    /**
     * 流程实例id
     */
    @ApiModelProperty(value = "流程实例id", position = 8)
    @TableField("`process_instance_id`")
    private String processInstanceId;

    /**
     * 流程实例业务key
     */
    @ApiModelProperty(value = "流程实例业务key", position = 9)
    @TableField("`process_instance_biz_key`")
    private String processInstanceBizKey;

    /**
     * 流程实例业务编码
     */
    @ApiModelProperty(value = "流程实例业务编码", position = 10)
    @TableField("`process_instance_biz_code`")
    private String processInstanceBizCode;

    /**
     * 表单数据
     */
    @ApiModelProperty(value = "表单数据", position = 11)
    @TableField("`form_data`")
    private String formData;

    /**
     * 组id
     */
    @ApiModelProperty(value = "组id", position = 12)
    @TableField("`group_id`")
    private Long groupId;

    /**
     * 组名称
     */
    @ApiModelProperty(value = "组名称", position = 13)
    @TableField("`group_name`")
    private String groupName;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态", position = 14)
    @TableField("`status`")
    private Integer status;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间", position = 15)
    @TableField("`end_time`")
    private Date endTime;

    /**
     * 上级流程实例id
     */
    @ApiModelProperty(value = "上级流程实例id", position = 16)
    @TableField("`parent_process_instance_id`")
    private String parentProcessInstanceId;
    /**
     * 流程节点内容
     */
    @ApiModelProperty(value = "流程节点内容", position = 17)
    @TableField("`process`")
    private String process;
    /**
     * 结果
     */
    @ApiModelProperty(value = "结果", position = 18)
    @TableField("`result`")
    private Integer result;


    /**
     * 租户id
     */
    @ApiModelProperty("租户id")
    @TableField("`tenant_id`")
    private String tenantId;
}

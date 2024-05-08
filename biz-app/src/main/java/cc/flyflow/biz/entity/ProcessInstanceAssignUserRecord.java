package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 流程节点记录-执行人
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 流程节点记录-执行人 </p>")
@Getter
@Setter
@Accessors(chain = true)
@TableName("`process_instance_assign_user_record`")
public class ProcessInstanceAssignUserRecord extends BaseEntity {


    /**
     * 流程id
     */
    @Schema(description = "流程id")
    @TableField("`flow_id`")
    private String flowId;

    /**
     * 流程实例id
     */
    @Schema(description = "流程实例id")
    @TableField("`process_instance_id`")
    private String processInstanceId;
    /**
     * 节点执行id
     */

    @Schema(description = "节点执行id")
    private String parentExecutionId;
    /**
     * 表单数据
     */
    @Schema(description = "表单数据")
    @TableField("`data`")
    private String data;
    @Schema(hidden = true)
    @TableField("`node_id`")
    private String nodeId;


    /**
     *  用户id
     */
    @Schema(description = "用户id")
    @TableField("`user_id`")
    private String userId;

    /**
     * 节点状态
     */
    @Schema(description = "节点状态")
    @TableField("`status`")
    private Integer status;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @TableField("`start_time`")
    private Date startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    @TableField("`end_time`")
    private Date endTime;

    /**
     * 执行id
     */
    @Schema(description = "执行id")
    @TableField("`execution_id`")
    private String executionId;

    /**
     *  任务id
     */
    @Schema(description = "任务id")
    @TableField("`task_id`")
    private String taskId;

    /**
     * 审批意见
     */
    @Schema(description = "审批意见")
    @TableField("`approve_desc`")
    private String approveDesc;

    /**
     *  节点名称
     */
    @Schema(description = "节点名称")
    @TableField("`node_name`")
    private String nodeName;

    /**
     * 任务类型
     */
    @Schema(description = "任务类型")
    @TableField("`task_type`")
    private String taskType;

    /**
     * 表单本地数据
     */
    @Schema(description = "表单本地数据")
    @TableField("`local_data`")
    private String localData;

    /**
     * 是否是自动完成
     */
    @Schema(description = "是否是自动完成")
    @TableField("`auto`")
    private Boolean auto;


}

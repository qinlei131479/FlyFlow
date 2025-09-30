package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.inner.api.entity.typehandler.BoolFieldTypeHandler;
import com.mybatisflex.annotation.Table;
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
@Table(value = "process_instance_assign_user_record", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class ProcessInstanceAssignUserRecord extends BaseEntity {


    /**
     * 流程id
     */
    @Schema(description = "流程id")
    @com.mybatisflex.annotation.Column("flow_id_col")
    private String flowId;

    /**
     * 流程实例id
     */
    @Schema(description = "流程实例id")
    @com.mybatisflex.annotation.Column("process_instance_id_col")
    private String processInstanceId;
    /**
     * 节点执行id
     */

    @Schema(description = "节点执行id")
    @com.mybatisflex.annotation.Column("parent_execution_id_col")
    private String parentExecutionId;
    /**
     * 表单数据
     */
    @Schema(description = "表单数据")
    @com.mybatisflex.annotation.Column("data_col")
    private String data;
    @Schema(hidden = true)
    @com.mybatisflex.annotation.Column("node_id_col")
    private String nodeId;
    /**
     * 节点唯一id
     */
    @com.mybatisflex.annotation.Column("node_unique_id_col")
    private String nodeUniqueId;

    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;

    /**
     * 节点状态
     */
    @Schema(description = "节点状态")
    @com.mybatisflex.annotation.Column("status_col")
    private Integer status;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @com.mybatisflex.annotation.Column("start_time_col")
    private Date startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    @com.mybatisflex.annotation.Column("end_time_col")
    private Date endTime;

    /**
     * 执行id
     */
    @Schema(description = "执行id")
    @com.mybatisflex.annotation.Column("execution_id_col")
    private String executionId;

    /**
     * 任务id
     */
    @Schema(description = "任务id")
    @com.mybatisflex.annotation.Column("task_id_col")
    private String taskId;

    /**
     * 审批意见
     */
    @Schema(description = "审批意见")
    @com.mybatisflex.annotation.Column("approve_desc_col")
    private String approveDesc;

    /**
     * 节点名称
     */
    @Schema(description = "节点名称")
    @com.mybatisflex.annotation.Column("node_name_col")
    private String nodeName;

    /**
     * 任务类型
     */
    @Schema(description = "任务类型")
    @com.mybatisflex.annotation.Column("task_type_col")
    private String taskType;

    /**
     * 表单本地数据
     */
    @Schema(description = "表单本地数据")
    @com.mybatisflex.annotation.Column("local_data_col")
    private String localData;

    /**
     * 是否是自动完成
     */
    @Schema(description = "是否是自动完成")
    @com.mybatisflex.annotation.Column(value = "auto_col", typeHandler = BoolFieldTypeHandler.class)
    private Boolean auto;


    /**
     * 流程所属租户id
     */
    @Schema(description = "流程所属租户id")
    @com.mybatisflex.annotation.Column("process_tenant_id_col")
    private String processTenantId;
    /**
     * 任务过期时间
     */
    @com.mybatisflex.annotation.Column("due_date_col")
    private Date dueDate;
    /**
     * 流程唯一id
     */
//    @com.mybatisflex.annotation.Column("flow_unique_id_col")
//    private String flowUniqueId;


}

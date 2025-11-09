package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 执行人异常记录
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "执行人异常记录")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_instance_assign_user_exception_record", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessInstanceAssignUserExceptionRecord extends BaseEntity {
    /**
     * 主id  即flyflow的节点id
     */
    @com.mybatisflex.annotation.Column("main_node_id_col")
    private String mainNodeId;
    /**
     * 业务节点唯一id
     */
    @com.mybatisflex.annotation.Column("main_node_unique_id_col")
    private String mainNodeUniqueId;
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
     * 任务id
     */
    @Schema(description = "任务id")
    @com.mybatisflex.annotation.Column("task_id_col")
    private String taskId;


    /**
     * 流程所属租户id
     */
    @Schema(description = "流程所属租户id")
    @com.mybatisflex.annotation.Column("process_tenant_id_col")
    private String processTenantId;

    /**
     * 节点类型
     */
    @Schema(description = "节点类型")
    @com.mybatisflex.annotation.Column("type_col")
    private Integer type;
    /**
     * 业务类型
     */
    @com.mybatisflex.annotation.Column("biz_type_col")
    private Integer bizType;
    /**
     * 描述内容
     */
    @Schema(description = "描述内容")
    @com.mybatisflex.annotation.Column("content_col")
    private String content;
    /**
     * 关联用户di
     */
    @Schema(description = "关联用户di")
    @com.mybatisflex.annotation.Column("target_user_id_col")
    private String targetUserId;


}

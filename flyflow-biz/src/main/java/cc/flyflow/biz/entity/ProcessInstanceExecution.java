package cc.flyflow.biz.entity;

import cc.flyflow.biz.config.InsertEntityListener;
import cc.flyflow.biz.config.UpdateEntityListener;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 流程实例执行id表
 * </p>
 *
 */
@Schema(description = "<p> 流程实例执行id表 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_instance_execution",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
public class ProcessInstanceExecution extends BaseEntity {
    /**
     * 执行id
     */
    @Schema(description = "执行id")
    @com.mybatisflex.annotation.Column("execution_id_col")
    private String executionId;
    /**
     * 上级的执行id
     */
    @Schema(description = "上级的执行id")
    @com.mybatisflex.annotation.Column("parent_execution_id_col")
    private String parentIdExecutionId;
    /**
     * 流程id
     */
    @Schema(description = "流程id")
    @com.mybatisflex.annotation.Column("flow_id_col")
    private String flowId;

    /**
     * 实例id
     */
    @Schema(description = "实例id")
    @com.mybatisflex.annotation.Column("process_instance_id_col")
    private String processInstanceId;

    /**
     * 节点id
     */
    @Schema(description = "节点id")
    @com.mybatisflex.annotation.Column("node_id_col")
    private String nodeId;


}

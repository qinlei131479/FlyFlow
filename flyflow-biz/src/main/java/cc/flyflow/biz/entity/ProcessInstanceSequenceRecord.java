package cc.flyflow.biz.entity;

import cc.flyflow.biz.config.InsertEntityListener;
import cc.flyflow.biz.config.UpdateEntityListener;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 流程连线记录
 */
@Schema(description = "流程连线记录")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_instance_sequence_record",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
public class ProcessInstanceSequenceRecord extends BaseEntity {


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
     * 流程唯一标识
     */
    @Schema(description = "流程唯一标识")
    @com.mybatisflex.annotation.Column("flow_unique_id_col")
    private String flowUniqueId;


    /**
     * 节点名字
     */
    @Schema(description = "节点名字")
    @com.mybatisflex.annotation.Column("node_name_col")
    private String nodeName;


    /**
     * 执行id
     */
    @Schema(description = "执行id")
    @com.mybatisflex.annotation.Column("execution_id_col")
    private String executionId;


    /**
     * 来源节点id
     */
    @Schema(description = "来源节点id")
    @com.mybatisflex.annotation.Column("source_node_id_col")
    private String sourceNodeId;
    /**
     * 目标节点id
     */
    @Schema(description = "目标节点id")
    @com.mybatisflex.annotation.Column("target_node_id_col")
    private String targetNodeId;


    /**
     * 分支的执行顺序
     */
    @Schema(description = "分支的执行顺序")
    @com.mybatisflex.annotation.Column("branch_index_col")
    private String branchIndex;




}

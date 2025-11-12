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

import java.util.Date;

/**
 * <p>
 * 流程节点记录
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 流程节点记录 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_instance_node_record", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessInstanceNodeRecord extends BaseEntity {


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
     * 业务节点唯一id
     */
    @com.mybatisflex.annotation.Column("main_node_unique_id_col")
    private String mainNodeUniqueId;;



    /**
     * 节点类型
     */
    @Schema(description = "节点类型")
    @com.mybatisflex.annotation.Column("node_type_col")
    private Integer nodeType;


    /**
     * 自动跳回到节点id
     */
    @Schema(description = "自动跳回到节点id")
    @com.mybatisflex.annotation.Column("auto_jump_to_node_id_col")
    private String autoJumpToNodeId;

    /**
     * 节点名字
     */
    @Schema(description = "节点名字")
    @com.mybatisflex.annotation.Column("node_name_col")
    private String nodeName;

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
     * 开始结束节点类型  1 开始节点 2结束节点
     */
    @com.mybatisflex.annotation.Column("start_end_main_node_type_col")
    private Integer startEndMainNodeType;

    /**
     * 上一层级id
     */
    @Schema(description = "上一层级id")
    @com.mybatisflex.annotation.Column("parent_node_id_col")
    private String parentNodeId;


    /**
     * 主id  即flyflow的节点id
     */
    @com.mybatisflex.annotation.Column("main_node_id_col")
    private String mainNodeId;
    /**
     * 审批结果
     */
    @com.mybatisflex.annotation.Column("approve_result_col")
    private Integer approveResult;
}

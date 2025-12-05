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
 * 流程抄送数据
 * </p>
 *
 * @author xiaoge
 * @since 2023-07-06
 */
@Schema(description = "<p> 流程抄送数据 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_instance_copy", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessInstanceCopy extends BaseEntity {


    /**
     * 流程发起时间
     */
    @Schema(description = "流程发起时间")
    @com.mybatisflex.annotation.Column("start_time_col")
    private Date startTime;

    /**
     * 当前节点时间
     */
    @Schema(description = "当前节点时间")
    @com.mybatisflex.annotation.Column("node_time_col")
    private Date nodeTime;

    /**
     * 发起人
     */
    @Schema(description = "发起人")
    @com.mybatisflex.annotation.Column("start_user_id_col")
    private String startUserId;

    /**
     * 流程id
     */
    @Schema(description = "流程id")
    @com.mybatisflex.annotation.Column("flow_id_col")
    private String flowId;
    /**
     * 节点唯一id
     */
    @com.mybatisflex.annotation.Column("node_unique_id_col")
    private String nodeUniqueId;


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

    /**
     * 分组id
     */
    @Schema(description = "分组id")
    @com.mybatisflex.annotation.Column("group_id_col")
    private String groupId;

    /**
     * 分组名称
     */
    @Schema(description = "分组名称")
    @com.mybatisflex.annotation.Column("group_name_col")
    private String groupName;

    /**
     * 流程名称
     */
    @Schema(description = "流程名称")
    @com.mybatisflex.annotation.Column("process_name_col")
    private String processName;

    /**
     * 节点 名称
     */
    @Schema(description = "节点 名称")
    @com.mybatisflex.annotation.Column("node_name_col")
    private String nodeName;

    /**
     * 表单数据
     */
    @Schema(description = "表单数据")
    @com.mybatisflex.annotation.Column("form_data_col")
    private String formData;

    /**
     * 抄送人id
     */
    @Schema(description = "抄送人id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;

    /**
     * 业务节点唯一id
     */
    @com.mybatisflex.annotation.Column("main_node_unique_id_col")
    private String mainNodeUniqueId;

    /**
     * 主id  即flyflow的节点id
     */
    @com.mybatisflex.annotation.Column("main_node_id_col")
    private String mainNodeId;

}

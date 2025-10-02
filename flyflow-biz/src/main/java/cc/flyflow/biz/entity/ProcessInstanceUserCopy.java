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
 * <p>
 * 流程抄送数据--用户和实例唯一值
 * </p>
 *
 * @author Vincent
 * @since 2023-10-26
 */
@Schema(description = "<p> 流程抄送数据--用户和实例唯一值 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_instance_user_copy", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessInstanceUserCopy extends BaseEntity {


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
     * 实例id
     */
    @Schema(description = "实例id")
    @com.mybatisflex.annotation.Column("process_instance_id_col")
    private String processInstanceId;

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
     * 抄送人id
     */
    @Schema(description = "抄送人id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;

}

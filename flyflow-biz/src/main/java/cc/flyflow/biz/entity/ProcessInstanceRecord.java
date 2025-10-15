package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.inner.api.entity.typehandler.BoolFieldTypeHandler;
import cc.flyflow.inner.api.entity.typehandler.NodeFieldTypeHandler;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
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

@Schema(description = "<p> 流程记录 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_instance_record", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessInstanceRecord extends BaseEntity {


    /**
     * 流程名字
     */

    @Schema(description = "流程名字")
    @com.mybatisflex.annotation.Column("name_col")
    private String name;

    /**
     * 发起人的主部门id
     */

    @Schema(description = "发起人的主部门id")
    @com.mybatisflex.annotation.Column("main_dept_id_col")
    private String mainDeptId;

    /**
     * 是否挂起了
     */
    @Schema(description = "是否挂起了")
    @com.mybatisflex.annotation.Column(value = "suspend_col", typeHandler = BoolFieldTypeHandler.class)
    private Boolean suspend;
    /**
     * 头像
     */

    @Schema(description = "头像")
    @com.mybatisflex.annotation.Column("logo_col")
    private String logo;

    /**
     * 用户id
     */

    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;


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
     * 流程实例业务key
     */

    @Schema(description = "流程实例业务key")
    @com.mybatisflex.annotation.Column("process_instance_biz_key_col")
    private String processInstanceBizKey;

    /**
     * 流程实例业务编码
     */

    @Schema(description = "流程实例业务编码")
    @com.mybatisflex.annotation.Column("process_instance_biz_code_col")
    private String processInstanceBizCode;

    /**
     * 表单数据
     */

    @Schema(description = "表单数据")
    @com.mybatisflex.annotation.Column(value = "form_data_col", isLarge = true)
    private String formData;

    /**
     * 组id
     */

    @Schema(description = "组id")
    @com.mybatisflex.annotation.Column("group_id_col")
    private String groupId;

    /**
     * 组名称
     */

    @Schema(description = "组名称")
    @com.mybatisflex.annotation.Column("group_name_col")
    private String groupName;

    /**
     * 状态
     */

    @Schema(description = "状态")
    @com.mybatisflex.annotation.Column("status_col")
    private Integer status;

    /**
     * 结束时间
     */

    @Schema(description = "结束时间")
    @com.mybatisflex.annotation.Column("end_time_col")
    private Date endTime;

    /**
     * 上级流程实例id
     */

    @Schema(description = "上级流程实例id")
    @com.mybatisflex.annotation.Column("parent_process_instance_id_col")
    private String parentProcessInstanceId;
    /**
     * 流程节点内容
     */

    @Schema(description = "流程节点内容")
    @com.mybatisflex.annotation.Column(value = "content_col", isLarge = true,typeHandler = NodeFieldTypeHandler.class)
    private Node content;
    /**
     * 结果
     */

    @Schema(description = "结果")
    @com.mybatisflex.annotation.Column("result_col")
    private Integer result;

    @com.mybatisflex.annotation.Column("parent_process_node_unique_id_col")
    private String parentProcessNodeUniqueId;

    /**
     * 上级流程 节点id
     */
    @com.mybatisflex.annotation.Column("parent_process_node_id_col")
    private String parentProcessNodeId;

}

package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.inner.api.entity.typehandler.BoolFieldTypeHandler;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 流程发起人
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 流程发起人 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_starter", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessStarter extends BaseEntity {


    /**
     * 用户id或者部门id
     */
    @Schema(description = "用户id或者部门id")
    @com.mybatisflex.annotation.Column("type_id_col")
    private String typeId;

    /**
     * 类型 user dept
     */
    @Schema(description = "类型 user dept")
    @com.mybatisflex.annotation.Column("type_col")
    private String type;

    /**
     * 流程表id
     */
    @Schema(description = "流程表id")
    @com.mybatisflex.annotation.Column("process_id_col")
    private String processId;

    /**
     * 流程id
     */
    @Schema(description = "流程id")
    @com.mybatisflex.annotation.Column("flow_id_col")
    private String flowId;

    /**
     * 数据
     */
    @Schema(description = "数据")
    @com.mybatisflex.annotation.Column("data_col")
    private String data;

    /**
     * 是否包含下级部门
     */
    @Schema(description = "是否包含下级部门")
    @com.mybatisflex.annotation.Column(value = "contain_children_dept_col", typeHandler = BoolFieldTypeHandler.class)
    private Boolean containChildrenDept;


}

package cc.flyflow.upms.entity;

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
 * 经办业务人员表
 *
 * @author xiaoge
 */

@Schema(description = "经办业务人员表")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "people_relation_detail", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class PeopleRelationDetail extends BaseEntity {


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
     * 是否包含下级部门
     */
    @Schema(description = "是否包含下级部门")
    @com.mybatisflex.annotation.Column(value = "contain_children_dept_col", typeHandler = BoolFieldTypeHandler.class)
    private Boolean containChildrenDept;

    /**
     * 业务类型 参与人 join 经办人 handle
     */
    @Schema(description = "业务类型 参与人 join 经办人 handle")
    @com.mybatisflex.annotation.Column("biz_type_col")
    private String bizType;
    /**
     * 业务关联编码
     */
    @Schema(description = "业务关联编码")
    @com.mybatisflex.annotation.Column("main_code_col")
    private String mainCode;

    /**
     * 业务编码
     */
    @Schema(description = "业务编码")
    @com.mybatisflex.annotation.Column("biz_code_col")
    private String bizCode;


}

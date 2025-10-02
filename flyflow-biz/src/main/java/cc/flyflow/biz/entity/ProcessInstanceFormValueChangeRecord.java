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
 * 流程表单变化记录
 */


@Schema(description = "流程表单变化记录")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_instance_form_value_change_record", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessInstanceFormValueChangeRecord extends BaseEntity {


    /**
     * 流程id
     */

    @Schema(description = "流程id")
    @com.mybatisflex.annotation.Column("flow_id_col")
    private String flowId;

    /**
     * 表单名称
     */

    @Schema(description = "表单名称")
    @com.mybatisflex.annotation.Column("form_name_col")
    private String formName;


    /**
     * 表单id
     */

    @Schema(description = "表单id")
    @com.mybatisflex.annotation.Column("form_id_col")
    private String formId;


    /**
     * 表单类型
     */

    @Schema(description = "表单类型")
    @com.mybatisflex.annotation.Column("form_type_col")
    private String formType;

    /**
     * 流程实例id
     */

    @Schema(description = "流程实例id")
    @com.mybatisflex.annotation.Column("process_instance_id_col")
    private String processInstanceId;
    /**
     * 用户id
     */

    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;

    /**
     * 旧值
     */

    @Schema(description = "旧值")
    @com.mybatisflex.annotation.Column("old_value_col")
    private String oldValue;

    /**
     * 新值
     */

    @Schema(description = "新值")
    @com.mybatisflex.annotation.Column("new_value_col")
    private String newValue;
    /**
     * 所属流程租户id
     */
    @com.mybatisflex.annotation.Column("process_tenant_id_col")
    private String processTenantId;


}

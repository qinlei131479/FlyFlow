package cc.flyflow.biz.entity;

import cc.flyflow.biz.config.FormItemVOFieldTypeHandler;
import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.inner.api.entity.typehandler.BoolFieldTypeHandler;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;


/**
 * @author xiaoge
 */
@Schema
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_form", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ProcessForm extends BaseEntity {


    /**
     * 流程唯一id
     */

    @Schema(description = "流程唯一id")
    @com.mybatisflex.annotation.Column("unique_id_col")
    private String uniqueId;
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
     * 表单内容
     */

    @Schema(description = "表单属性")
    @com.mybatisflex.annotation.Column(value = "content_col", isLarge = true, typeHandler = FormItemVOFieldTypeHandler.class)
    private FormItemVO content;

    /**
     * 是否必填
     */
    @Schema(description = "是否必填")
    @com.mybatisflex.annotation.Column(value = "required_col", typeHandler = BoolFieldTypeHandler.class)
    private Boolean required;
    /**
     * 排序
     */
    @com.mybatisflex.annotation.Column("sort_index")
    private Integer sortIndex;

}

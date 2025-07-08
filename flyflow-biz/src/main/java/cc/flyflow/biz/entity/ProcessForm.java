package cc.flyflow.biz.entity;

import cc.flyflow.biz.config.InsertEntityListener;
import cc.flyflow.biz.config.UpdateEntityListener;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;



@Schema
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "process_form",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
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
    @com.mybatisflex.annotation.Column("content_col")
    private String content;



}

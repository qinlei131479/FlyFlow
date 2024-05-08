package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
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
@TableName("`process_instance_form_value_change_record`")
public class ProcessInstanceFormValueChangeRecord extends BaseEntity {



    /**
     * 流程id
     */

    @Schema(description = "流程id")
    @TableField("`flow_id`")
    private String flowId;

    /**
     * 表单名称
     */

    @Schema(description = "表单名称")
    @TableField("`form_name`")
    private String formName;


    /**
     * 表单id
     */

    @Schema(description = "表单id")
    @TableField("`form_id`")
    private String formId;


    /**
     * 表单类型
     */

    @Schema(description = "表单类型")
    @TableField("`form_type`")
    private String formType;

    /**
     * 流程实例id
     */

    @Schema(description = "流程实例id")
    @TableField("`process_instance_id`")
    private String processInstanceId;
    /**
     * 用户id
     */

    @Schema(description = "用户id")
    @TableField("`user_id`")
    private String userId;

    /**
     * 旧值
     */

    @Schema(description = "旧值")
    @TableField("`old_value`")
    private String oldValue;

    /**
     * 新值
     */

    @Schema(description = "新值")
    @TableField("`new_value`")
    private String newValue;



}

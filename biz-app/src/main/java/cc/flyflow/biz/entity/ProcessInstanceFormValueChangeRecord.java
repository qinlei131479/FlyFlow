package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 流程表单变化记录
 */

@ApiModel(description = "流程表单变化记录")
@Getter
@Setter
@Accessors(chain = true)
@TableName("`process_instance_form_value_change_record`")
public class ProcessInstanceFormValueChangeRecord extends BaseEntity {



    /**
     * 流程id
     */
    @ApiModelProperty("流程id")
    @TableField("`flow_id`")
    private String flowId;

    /**
     * 表单名称
     */
    @ApiModelProperty("表单名称")
    @TableField("`form_name`")
    private String formName;


    /**
     * 表单id
     */
    @ApiModelProperty("表单id")
    @TableField("`form_id`")
    private String formId;


    /**
     * 表单类型
     */
    @ApiModelProperty("表单类型")
    @TableField("`form_type`")
    private String formType;

    /**
     * 流程实例id
     */
    @ApiModelProperty("流程实例id")
    @TableField("`process_instance_id`")
    private String processInstanceId;
    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @TableField("`user_id`")
    private String userId;

    /**
     * 旧值
     */
    @ApiModelProperty("旧值")
    @TableField("`old_value`")
    private String oldValue;

    /**
     * 新值
     */
    @ApiModelProperty("新值")
    @TableField("`new_value`")
    private String newValue;



}

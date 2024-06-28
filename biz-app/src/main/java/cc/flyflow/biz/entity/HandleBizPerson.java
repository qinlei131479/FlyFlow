package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 经办业务人员表
 */

@Schema(description = "经办业务人员表")
@Getter
@Setter
@Accessors(chain = true)
public class HandleBizPerson extends BaseEntity {


    /**
     * 用户id或者部门id
     */
    @Schema(description = "用户id或者部门id")
    @TableField("`type_id`")
    private String typeId;

    /**
     *  类型 user dept
     */
    @Schema(description = "类型 user dept")
    @TableField("`type`")
    private String type;


    /**
     * 是否包含下级部门
     */
    @Schema(description = "是否包含下级部门")
    @TableField("contain_children_dept")
    private Boolean containChildrenDept;

    /**
     * 业务类型 参与人 join 经办人 handle
     */
    @Schema(description = "业务类型 参与人 join 经办人 handle")
    @TableField("biz_type")
    private String bizType;
    /**
     * 业务关联编码
     */
    @Schema(description = "业务关联编码")
    @TableField("biz_relation_code")
    private String bizRelationCode;

    /**
     * 业务编码
     */
    @Schema(description = "业务编码")
    @TableField("`bizCode`")
    private String bizCode;



}

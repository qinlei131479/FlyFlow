package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 经办业务表
 */

@Schema(description = "经办业务表")
@Getter
@Setter
@Accessors(chain = true)
public class PeopleRelationBiz extends BaseEntity {


    /**
     * 名字
     */

    @Schema(description = "名字")
    @TableField("`name`")
    private String name;

    /**
     * 备注
     */

    @Schema(description = "备注")
    @TableField("`remark`")
    private String remark;


    /**
     * 编码
     */

    @Schema(description = "编码")
    @TableField("`code`")
    private String code;
    /**
     * 状态 1正常2禁用
     */

    @Schema(description = "状态 1正常2禁用")
    @TableField("`status`")
    private Integer status;


}

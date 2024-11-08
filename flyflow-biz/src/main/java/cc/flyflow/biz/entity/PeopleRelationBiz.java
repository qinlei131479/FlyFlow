package cc.flyflow.biz.entity;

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
    @com.mybatisflex.annotation.Column("name_col")
    private String name;

    /**
     * 备注
     */

    @Schema(description = "备注")
    @com.mybatisflex.annotation.Column("remark_col")
    private String remark;


    /**
     * 编码
     */

    @Schema(description = "编码")
    @com.mybatisflex.annotation.Column("code_col")
    private String code;
    /**
     * 状态 1正常2禁用
     */

    @Schema(description = "状态 1正常2禁用")
    @com.mybatisflex.annotation.Column("status_col")
    private Integer status;


}

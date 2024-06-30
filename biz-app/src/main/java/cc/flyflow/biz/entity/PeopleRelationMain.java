package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 经办业务关联表
 */

@Schema(description = "经办业务关联表")
@Getter
@Setter
@Accessors(chain = true)
public class PeopleRelationMain extends BaseEntity {


    /**
     * 经办标题
     */

    @Schema(description = "经办标题")
    @TableField("`handle_title`")
    private String handleTitle;

    /**
     * 参与标题
     */

    @Schema(description = "参与标题")
    @TableField("`join_title`")
    private String joinTitle;


    /**
     * 编码
     */

    @Schema(description = "编码")
    @TableField("`code`")
    private String code;
    /**
     * 业务编码
     */
    @Schema(description = "业务编码")
    @TableField("`biz_code`")
    private String bizCode;



}

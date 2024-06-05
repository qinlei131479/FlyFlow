package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 用户-标签
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Getter
@Setter
@Accessors(chain = true)
public class UserLabel extends BaseEntity {

    /**
     * 用户id
     */
    @TableField("`user_id`")
    private String userId;

    /**
     * 角色id
     */
    @TableField("`label_key`")
    private String labelKey;

    /**
     * 标签组key
     */
    @Schema(description = "标签组key")
    @TableField("`label_group_key`")
    private String labelGroupKey;
    /**
     * 用来查询的标签key
     */
    @TableField("`query_label_key`")
    private String queryLabelKey;
}

package cc.flyflow.upms.entity;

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
 * <p>
 * 用户-标签
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 用户-标签 </p>")
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "user_label", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class UserLabel extends BaseEntity {

    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;

    /**
     * 角色id
     */
    @Schema(description = "角色id")
    @com.mybatisflex.annotation.Column("label_key_col")
    private String labelKey;

    /**
     * 标签组key
     */
    @Schema(description = "标签组key")
    @com.mybatisflex.annotation.Column("label_group_key_col")
    private String labelGroupKey;
    /**
     * 用来查询的标签key
     */
    @Schema(description = "用来查询的标签key")
    @com.mybatisflex.annotation.Column("query_label_key_col")
    private String queryLabelKey;
}

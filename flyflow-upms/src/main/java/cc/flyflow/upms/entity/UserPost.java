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
 * 用户-岗位
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 用户-岗位 </p>")
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "user_post", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class UserPost extends BaseEntity {

    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;

    /**
     * 岗位id
     */
    @Schema(description = "岗位id")
    @com.mybatisflex.annotation.Column("post_id_col")
    private String postId;
}

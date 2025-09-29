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
 * 用户-角色
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 用户-角色 </p>")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Table(value = "user_role", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class UserRole extends BaseEntity {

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
    @com.mybatisflex.annotation.Column("role_id_col")
    private String roleId;
}

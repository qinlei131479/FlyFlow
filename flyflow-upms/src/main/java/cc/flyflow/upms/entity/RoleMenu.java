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
 * 角色和菜单关联表
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 角色和菜单关联表 </p>")
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "role_menu", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class RoleMenu extends BaseEntity {

    /**
     * 角色ID
     */
    @Schema(description = "角色ID")
    @com.mybatisflex.annotation.Column("role_id_col")
    private String roleId;

    /**
     * 菜单ID
     */
    @Schema(description = "菜单ID")
    @com.mybatisflex.annotation.Column("menu_id_col")
    private String menuId;

}

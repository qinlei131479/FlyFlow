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
 * 角色
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */

@Schema(description = "<p> 角色 </p>")
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "role", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class Role extends BaseEntity {


    /**
     * 角色名字
     */

    @Schema(description = "角色名字")
    @com.mybatisflex.annotation.Column("name_col")
    private String name;


    /**
     * 角色唯一编码
     */

    @Schema(description = "角色唯一编码")
    @com.mybatisflex.annotation.Column("key_col")
    private String key;
    /**
     * 角色状态 1正常2禁用
     */

    @Schema(description = "角色状态 1正常2禁用")
    @com.mybatisflex.annotation.Column("status_col")
    private Integer status;


}

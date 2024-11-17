package cc.flyflow.biz.entity;

import cc.flyflow.biz.config.BoolFieldTypeHandler;
import cc.flyflow.biz.config.InsertEntityListener;
import cc.flyflow.biz.config.UpdateEntityListener;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 菜单管理
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 菜单管理 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "menu",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
public class Menu  extends BaseEntity {

    /**
     * 父菜单ID
     */
    @Schema(description = "父菜单ID")
    @Column("parent_id_col")
    private String parentId;

    @Schema(hidden = true)
    @Column("unique_id_col")
    private String uniqueId;



    /**
     * 菜单名称
     */
    @Schema(description = "菜单名称")
    @Column("name_col")
    private String name;

    /**
     * 菜单类型(1:菜单；2:目录；3:外链；4:按钮)
     */
    @Schema(description = "菜单类型(1:菜单；2:目录；3:外链；4:按钮)")
    @Column("type_col")
    private Integer type;

    /**
     * 路由路径(浏览器地址栏路径)
     */
    @Schema(description = "路由路径(浏览器地址栏路径)")
    @Column("path_col")
    private String path;

    /**
     * 组件路径(vue页面完整路径，省略.vue后缀)
     */
    @Schema(description = "组件路径(vue页面完整路径，省略.vue后缀)")
    @Column("component_col")
    private String component;

    /**
     * 权限标识
     */
    @Schema(description = "权限标识")
    @Column("perm_col")
    private String perm;

    /**
     * 显示状态(1-显示;0-隐藏)
     */
    @Schema(description = "显示状态(1-显示;0-隐藏)")
    @Column(value = "visible_col",typeHandler = BoolFieldTypeHandler.class)
    private Boolean visible;

    /**
     * 排序
     */
    @Schema(description = "排序")
    @Column("sort_col")
    private Integer sort;

    /**
     * 菜单图标
     */
    @Schema(description = "菜单图标")
    @Column("icon_col")
    private String icon;

    /**
     * 跳转路径
     */
    @Schema(description = "跳转路径")
    @Column("redirect_col")
    private String redirect;
    /**
     * 角色id
     */
    @Column(value = "role_id_col",ignore = true)
    private String roleId;

}

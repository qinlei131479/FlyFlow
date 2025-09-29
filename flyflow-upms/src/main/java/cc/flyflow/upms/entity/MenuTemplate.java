package cc.flyflow.upms.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.inner.api.entity.typehandler.BoolFieldTypeHandler;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 菜单管理-模板
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "menu_template", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class MenuTemplate extends BaseEntity {

    /**
     * 父菜单ID
     */
    @Column("parent_id_col")
    private String parentId;

    @Column("unique_id_col")
    private String uniqueId;
    /**
     * 菜单唯一标识
     */
    @Column("name_col")
    private String name;
    /**
     * 菜单名称
     */
    @Column("title_col")
    private String title;

    /**
     * 菜单类型(1:菜单；2:目录；3:外链；4:按钮)
     */
    @Column("type_col")
    private Integer type;

    /**
     * 路由路径(浏览器地址栏路径)
     */
    @Column("path_col")
    private String path;

    /**
     * 组件路径(vue页面完整路径，省略.vue后缀)
     */
    @Column("component_col")
    private String component;

    /**
     * 权限标识
     */
    @Column("perm_col")
    private String perm;

    /**
     * 显示状态(1-显示;0-隐藏)
     */
    @Column(value = "visible_col", typeHandler = BoolFieldTypeHandler.class)
    private Boolean visible;

    /**
     * 是否可以分发给租户
     */
    @Column(value = "is_tenant_col", typeHandler = BoolFieldTypeHandler.class)
    private Boolean tenant;

    /**
     * 排序
     */
    @Column("sort_col")
    private Integer sort;

    /**
     * 菜单图标
     */
    @Column("icon_col")
    private String icon;

    /**
     * 跳转路径
     */
    @Column("redirect_col")
    private String redirect;
    /**
     * 角色id
     */
    @Column(value = "role_id_col", ignore = true)
    private String roleId;
}

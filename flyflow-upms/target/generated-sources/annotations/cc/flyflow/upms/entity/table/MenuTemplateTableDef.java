package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class MenuTemplateTableDef extends TableDef {

    /**
     * <p>
 菜单管理-模板
 </p>

 @author Vincent
 @since 2023-07-06
     */
    public static final MenuTemplateTableDef MENU_TEMPLATE = new MenuTemplateTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 菜单图标
     */
    public final QueryColumn ICON = new QueryColumn(this, "icon_col");

    /**
     * 菜单唯一标识
     */
    public final QueryColumn NAME = new QueryColumn(this, "name_col");

    /**
     * 路由路径(浏览器地址栏路径)
     */
    public final QueryColumn PATH = new QueryColumn(this, "path_col");

    /**
     * 权限标识
     */
    public final QueryColumn PERM = new QueryColumn(this, "perm_col");

    /**
     * 排序
     */
    public final QueryColumn SORT = new QueryColumn(this, "sort_col");

    /**
     * 菜单类型(1:菜单；2:目录；3:外链；4:按钮)
     */
    public final QueryColumn TYPE = new QueryColumn(this, "type_col");

    /**
     * 菜单名称
     */
    public final QueryColumn TITLE = new QueryColumn(this, "title_col");

    /**
     * 是否可以分发给租户
     */
    public final QueryColumn TENANT = new QueryColumn(this, "is_tenant_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 显示状态(1-显示;0-隐藏)
     */
    public final QueryColumn VISIBLE = new QueryColumn(this, "visible_col");

    /**
     * 父菜单ID
     */
    public final QueryColumn PARENT_ID = new QueryColumn(this, "parent_id_col");

    /**
     * 跳转路径
     */
    public final QueryColumn REDIRECT = new QueryColumn(this, "redirect_col");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    public final QueryColumn UNIQUE_ID = new QueryColumn(this, "unique_id_col");

    /**
     * 组件路径(vue页面完整路径，省略.vue后缀)
     */
    public final QueryColumn COMPONENT = new QueryColumn(this, "component_col");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, ICON, NAME, PATH, PERM, SORT, TYPE, TITLE, TENANT, VISIBLE, PARENT_ID, REDIRECT, TENANT_ID, UNIQUE_ID, COMPONENT, CREATE_TIME, UPDATE_TIME};

    public MenuTemplateTableDef() {
        super("", "menu_template");
    }

    private MenuTemplateTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public MenuTemplateTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new MenuTemplateTableDef("", "menu_template", alias));
    }

}

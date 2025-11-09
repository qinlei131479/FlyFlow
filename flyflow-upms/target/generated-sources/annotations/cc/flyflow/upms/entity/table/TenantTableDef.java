package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class TenantTableDef extends TableDef {

    /**
     * <p>
 租户
 </p>

 @author Vincent
 @since 2023-07-06
     */
    public static final TenantTableDef TENANT = new TenantTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 名称
     */
    public final QueryColumn NAME = new QueryColumn(this, "name_col");

    public final QueryColumn STATUS = new QueryColumn(this, "status_col");

    /**
     * 管理员id
     */
    public final QueryColumn ADMIN_ID = new QueryColumn(this, "admin_id_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    public final QueryColumn ADMIN_NAME = new QueryColumn(this, "admin_name_col");

    /**
     * 管理员手机号
     */
    public final QueryColumn ADMIN_PHONE = new QueryColumn(this, "admin_phone_col");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 默认的外部任务对接人id
     */
    public final QueryColumn DEFAULT_EXTERNAL_TASK_RECIPIENT_ID = new QueryColumn(this, "default_external_task_recipient_id_col");

    /**
     * 默认的外部任务对接人信息  包括id和姓名
     */
    public final QueryColumn DEFAULT_EXTERNAL_TASK_RECIPIENT_CONTENT = new QueryColumn(this, "default_external_task_recipient_content_col");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, NAME, STATUS, ADMIN_ID, TENANT_ID, ADMIN_NAME, ADMIN_PHONE, CREATE_TIME, UPDATE_TIME, DEFAULT_EXTERNAL_TASK_RECIPIENT_ID, DEFAULT_EXTERNAL_TASK_RECIPIENT_CONTENT};

    public TenantTableDef() {
        super("", "tenant");
    }

    private TenantTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public TenantTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new TenantTableDef("", "tenant", alias));
    }

}

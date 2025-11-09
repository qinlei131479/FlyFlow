package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class ExternalTenantConfigTableDef extends TableDef {

    /**
     * <p>
 外部租户配置
 </p>

 @author Vincent
 @since 2023-07-06
     */
    public static final ExternalTenantConfigTableDef EXTERNAL_TENANT_CONFIG = new ExternalTenantConfigTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 1启用0禁用
 状态 {@link StatusEnum}
     */
    public final QueryColumn STATUS = new QueryColumn(this, "status_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 外部任务对接人id
     */
    public final QueryColumn TASK_RECIPIENT_ID = new QueryColumn(this, "task_recipient_id_col");

    /**
     * 外部租户id
     */
    public final QueryColumn EXTERNAL_TENANT_ID = new QueryColumn(this, "external_tenant_id_col");

    /**
     * 外部对接人信息
     */
    public final QueryColumn TASK_RECIPIENT_INFO = new QueryColumn(this, "task_recipient_info_col");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, STATUS, TENANT_ID, CREATE_TIME, UPDATE_TIME, TASK_RECIPIENT_ID, EXTERNAL_TENANT_ID, TASK_RECIPIENT_INFO};

    public ExternalTenantConfigTableDef() {
        super("", "external_tenant_config");
    }

    private ExternalTenantConfigTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public ExternalTenantConfigTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new ExternalTenantConfigTableDef("", "external_tenant_config", alias));
    }

}

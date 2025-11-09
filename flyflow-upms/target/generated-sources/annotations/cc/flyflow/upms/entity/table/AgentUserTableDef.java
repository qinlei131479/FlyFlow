package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class AgentUserTableDef extends TableDef {

    /**
     * 代理用户

 @author Vincent
 @since 2023-07-06
     */
    public static final AgentUserTableDef AGENT_USER = new AgentUserTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn STATUS = new QueryColumn(this, "status_col");

    /**
     * 用户id
     */
    public final QueryColumn USER_ID = new QueryColumn(this, "user_id_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 生效结束日期
     */
    public final QueryColumn END_DATE = new QueryColumn(this, "end_date_col");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    /**
     * 生效开始日期
     */
    public final QueryColumn START_DATE = new QueryColumn(this, "start_date_col");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 前端传递的回显信息
     */
    public final QueryColumn USER_CONTENT = new QueryColumn(this, "user_content_col");

    /**
     * 代理人用户id
     */
    public final QueryColumn TARGET_USER_ID = new QueryColumn(this, "target_user_id_col");

    /**
     * 前端传递的回显信息
     */
    public final QueryColumn TARGET_USER_CONTENT = new QueryColumn(this, "target_user_content_col");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, STATUS, USER_ID, END_DATE, TENANT_ID, START_DATE, CREATE_TIME, UPDATE_TIME, USER_CONTENT, TARGET_USER_ID, TARGET_USER_CONTENT};

    public AgentUserTableDef() {
        super("", "agent_user");
    }

    private AgentUserTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public AgentUserTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new AgentUserTableDef("", "agent_user", alias));
    }

}

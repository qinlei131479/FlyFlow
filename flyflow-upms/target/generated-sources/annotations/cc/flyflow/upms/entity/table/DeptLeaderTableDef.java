package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class DeptLeaderTableDef extends TableDef {

    /**
     * 部门-主管表

 @author Vincent
 @since 2023-12-27
     */
    public static final DeptLeaderTableDef DEPT_LEADER = new DeptLeaderTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 部门id
     */
    public final QueryColumn DEPT_ID = new QueryColumn(this, "dept_id_col");

    /**
     * 主管user_id
     */
    public final QueryColumn USER_ID = new QueryColumn(this, "user_id_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, DEPT_ID, USER_ID, TENANT_ID, CREATE_TIME, UPDATE_TIME};

    public DeptLeaderTableDef() {
        super("", "dept_leader");
    }

    private DeptLeaderTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public DeptLeaderTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new DeptLeaderTableDef("", "dept_leader", alias));
    }

}

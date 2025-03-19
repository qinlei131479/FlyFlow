package cc.flyflow.biz.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class WorkDateTableDef extends TableDef {

    /**
     * 工作日
     */
    public static final WorkDateTableDef WORK_DATE = new WorkDateTableDef();

    /**
     * 用户id
     */
    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 日期
     */
    public final QueryColumn DATE = new QueryColumn(this, "date_col");

    /**
     * 类型 1工作日 2休息日
     */
    public final QueryColumn TYPE = new QueryColumn(this, "type_col");

    /**
     * 逻辑删除字段
     */
    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 租户id
     */
    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    /**
     * 创建时间
     */
    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    /**
     * 更新时间
     */
    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, DATE, TYPE, TENANT_ID, CREATE_TIME, UPDATE_TIME};

    public WorkDateTableDef() {
        super("", "work_date");
    }

    private WorkDateTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public WorkDateTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new WorkDateTableDef("", "work_date", alias));
    }

}

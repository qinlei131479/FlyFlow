package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class DeptTableDef extends TableDef {

    /**
     * <p>
 部门表
 </p>

 @author Vincent
 @since 2023-07-06
     */
    public static final DeptTableDef DEPT = new DeptTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 部门名
     */
    public final QueryColumn NAME = new QueryColumn(this, "name_col");

    public final QueryColumn SORT = new QueryColumn(this, "sort_col");

    public final QueryColumn STATUS = new QueryColumn(this, "status_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 上级部门id
     */
    public final QueryColumn PARENT_ID = new QueryColumn(this, "parent_id_col");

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
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, NAME, SORT, STATUS, PARENT_ID, TENANT_ID, CREATE_TIME, UPDATE_TIME};

    public DeptTableDef() {
        super("", "dept");
    }

    private DeptTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public DeptTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new DeptTableDef("", "dept", alias));
    }

}

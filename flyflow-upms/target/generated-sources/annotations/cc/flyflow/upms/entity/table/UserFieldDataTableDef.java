package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class UserFieldDataTableDef extends TableDef {

    /**
     * <p>
 用户字段-数据
 </p>

 @author Vincent
 @since 2023-07-06
     */
    public static final UserFieldDataTableDef USER_FIELD_DATA = new UserFieldDataTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 字段
     */
    public final QueryColumn KEY = new QueryColumn(this, "key_col");

    /**
     * 数据
     */
    public final QueryColumn DATA = new QueryColumn(this, "data_col");

    /**
     * 用户id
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
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, KEY, DATA, USER_ID, TENANT_ID, CREATE_TIME, UPDATE_TIME};

    public UserFieldDataTableDef() {
        super("", "user_field_data");
    }

    private UserFieldDataTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public UserFieldDataTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new UserFieldDataTableDef("", "user_field_data", alias));
    }

}

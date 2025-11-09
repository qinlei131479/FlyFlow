package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class UserFieldTableDef extends TableDef {

    /**
     * <p>
 用户字段
 </p>

 @author Vincent
 @since 2023-07-06
     */
    public static final UserFieldTableDef USER_FIELD = new UserFieldTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 字段
     */
    public final QueryColumn KEY = new QueryColumn(this, "key_col");

    /**
     * 用户名
     */
    public final QueryColumn NAME = new QueryColumn(this, "name_col");

    /**
     * 字段类型
     */
    public final QueryColumn TYPE = new QueryColumn(this, "type_col");

    /**
     * 配置json字符串
     */
    public final QueryColumn PROPS = new QueryColumn(this, "props_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 是否必填
     */
    public final QueryColumn REQUIRED = new QueryColumn(this, "required_col");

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
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, KEY, NAME, TYPE, PROPS, REQUIRED, TENANT_ID, CREATE_TIME, UPDATE_TIME};

    public UserFieldTableDef() {
        super("", "user_field");
    }

    private UserFieldTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public UserFieldTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new UserFieldTableDef("", "user_field", alias));
    }

}

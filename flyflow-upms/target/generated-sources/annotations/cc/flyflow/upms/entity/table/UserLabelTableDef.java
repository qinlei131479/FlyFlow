package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class UserLabelTableDef extends TableDef {

    /**
     * <p>
 用户-标签
 </p>

 @author Vincent
 @since 2023-07-06
     */
    public static final UserLabelTableDef USER_LABEL = new UserLabelTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 用户id
     */
    public final QueryColumn USER_ID = new QueryColumn(this, "user_id_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 角色id
     */
    public final QueryColumn LABEL_KEY = new QueryColumn(this, "label_key_col");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 标签组key
     */
    public final QueryColumn LABEL_GROUP_KEY = new QueryColumn(this, "label_group_key_col");

    /**
     * 用来查询的标签key
     */
    public final QueryColumn QUERY_LABEL_KEY = new QueryColumn(this, "query_label_key_col");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, USER_ID, LABEL_KEY, TENANT_ID, CREATE_TIME, UPDATE_TIME, LABEL_GROUP_KEY, QUERY_LABEL_KEY};

    public UserLabelTableDef() {
        super("", "user_label");
    }

    private UserLabelTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public UserLabelTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new UserLabelTableDef("", "user_label", alias));
    }

}

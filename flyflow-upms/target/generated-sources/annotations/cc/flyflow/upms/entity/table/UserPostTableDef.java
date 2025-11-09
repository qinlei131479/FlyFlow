package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class UserPostTableDef extends TableDef {

    /**
     * <p>
 用户-岗位
 </p>

 @author Vincent
 @since 2023-07-06
     */
    public static final UserPostTableDef USER_POST = new UserPostTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 岗位id
     */
    public final QueryColumn POST_ID = new QueryColumn(this, "post_id_col");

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
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, POST_ID, USER_ID, TENANT_ID, CREATE_TIME, UPDATE_TIME};

    public UserPostTableDef() {
        super("", "user_post");
    }

    private UserPostTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public UserPostTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new UserPostTableDef("", "user_post", alias));
    }

}

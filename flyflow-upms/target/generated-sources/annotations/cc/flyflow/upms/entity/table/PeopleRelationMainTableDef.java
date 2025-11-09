package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class PeopleRelationMainTableDef extends TableDef {

    /**
     * 经办业务关联表

 @author huiju
     */
    public static final PeopleRelationMainTableDef PEOPLE_RELATION_MAIN = new PeopleRelationMainTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 编码
     */
    public final QueryColumn CODE = new QueryColumn(this, "code_col");

    /**
     * 业务编码
     */
    public final QueryColumn BIZ_CODE = new QueryColumn(this, "biz_code_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    /**
     * 参与标题
     */
    public final QueryColumn JOIN_TITLE = new QueryColumn(this, "join_title_col");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 经办标题
     */
    public final QueryColumn HANDLE_TITLE = new QueryColumn(this, "handle_title_col");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, CODE, BIZ_CODE, TENANT_ID, JOIN_TITLE, CREATE_TIME, UPDATE_TIME, HANDLE_TITLE};

    public PeopleRelationMainTableDef() {
        super("", "people_relation_main");
    }

    private PeopleRelationMainTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public PeopleRelationMainTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new PeopleRelationMainTableDef("", "people_relation_main", alias));
    }

}

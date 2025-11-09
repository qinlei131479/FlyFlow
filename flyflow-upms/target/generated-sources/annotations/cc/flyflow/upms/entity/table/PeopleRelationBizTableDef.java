package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class PeopleRelationBizTableDef extends TableDef {

    /**
     * 经办业务表

 @author huiju
     */
    public static final PeopleRelationBizTableDef PEOPLE_RELATION_BIZ = new PeopleRelationBizTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 编码
     */
    public final QueryColumn CODE = new QueryColumn(this, "code_col");

    /**
     * 名字
     */
    public final QueryColumn NAME = new QueryColumn(this, "name_col");

    /**
     * 备注
     */
    public final QueryColumn REMARK = new QueryColumn(this, "remark_col");

    /**
     * 状态 1正常2禁用
     */
    public final QueryColumn STATUS = new QueryColumn(this, "status_col");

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
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, CODE, NAME, REMARK, STATUS, TENANT_ID, CREATE_TIME, UPDATE_TIME};

    public PeopleRelationBizTableDef() {
        super("", "people_relation_biz");
    }

    private PeopleRelationBizTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public PeopleRelationBizTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new PeopleRelationBizTableDef("", "people_relation_biz", alias));
    }

}

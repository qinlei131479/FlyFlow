package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class PeopleRelationDetailTableDef extends TableDef {

    /**
     * 经办业务人员表

 @author huiju
     */
    public static final PeopleRelationDetailTableDef PEOPLE_RELATION_DETAIL = new PeopleRelationDetailTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 类型 user dept
     */
    public final QueryColumn TYPE = new QueryColumn(this, "type_col");

    /**
     * 用户id或者部门id
     */
    public final QueryColumn TYPE_ID = new QueryColumn(this, "type_id_col");

    /**
     * 业务编码
     */
    public final QueryColumn BIZ_CODE = new QueryColumn(this, "biz_code_col");

    /**
     * 业务类型 参与人 join 经办人 handle
     */
    public final QueryColumn BIZ_TYPE = new QueryColumn(this, "biz_type_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 业务关联编码
     */
    public final QueryColumn MAIN_CODE = new QueryColumn(this, "main_code_col");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 是否包含下级部门
     */
    public final QueryColumn CONTAIN_CHILDREN_DEPT = new QueryColumn(this, "contain_children_dept_col");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, TYPE, TYPE_ID, BIZ_CODE, BIZ_TYPE, MAIN_CODE, TENANT_ID, CREATE_TIME, UPDATE_TIME, CONTAIN_CHILDREN_DEPT};

    public PeopleRelationDetailTableDef() {
        super("", "people_relation_detail");
    }

    private PeopleRelationDetailTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public PeopleRelationDetailTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new PeopleRelationDetailTableDef("", "people_relation_detail", alias));
    }

}

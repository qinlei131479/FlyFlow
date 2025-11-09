package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class DictTableDef extends TableDef {

    /**
     * 字典
     */
    public static final DictTableDef DICT = new DictTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 字典项名称
     */
    public final QueryColumn NAME = new QueryColumn(this, "name_col");

    /**
     * 排序
     */
    public final QueryColumn SORT = new QueryColumn(this, "sort_col");

    /**
     * 字典项值
     */
    public final QueryColumn VALUE = new QueryColumn(this, "value_col");

    /**
     * 备注
     */
    public final QueryColumn REMARK = new QueryColumn(this, "remark_col");

    /**
     * 状态(1:正常;0:禁用)
     */
    public final QueryColumn STATUS = new QueryColumn(this, "status_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    /**
     * 字典类型编码
     */
    public final QueryColumn TYPE_CODE = new QueryColumn(this, "type_code_col");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 上级字典
     */
    public final QueryColumn PARENT_VALUE = new QueryColumn(this, "parent_value_col");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, NAME, SORT, VALUE, REMARK, STATUS, TENANT_ID, TYPE_CODE, CREATE_TIME, UPDATE_TIME, PARENT_VALUE};

    public DictTableDef() {
        super("", "dict");
    }

    private DictTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public DictTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new DictTableDef("", "dict", alias));
    }

}

package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class DictTypeTableDef extends TableDef {

    /**
     * 字典类型
     */
    public static final DictTypeTableDef DICT_TYPE = new DictTypeTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 类型编码
     */
    public final QueryColumn CODE = new QueryColumn(this, "code_col");

    /**
     * 类型名称
     */
    public final QueryColumn NAME = new QueryColumn(this, "name_col");

    /**
     * 备注
     */
    public final QueryColumn REMARK = new QueryColumn(this, "remark_col");

    /**
     * 状态(0:正常;1:禁用)
     */
    public final QueryColumn STATUS = new QueryColumn(this, "status_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 数据类型 普通列表list  树形tree
     */
    public final QueryColumn DATA_TYPE = new QueryColumn(this, "data_type_col");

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
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, CODE, NAME, REMARK, STATUS, DATA_TYPE, TENANT_ID, CREATE_TIME, UPDATE_TIME};

    public DictTypeTableDef() {
        super("", "dict_type");
    }

    private DictTypeTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public DictTypeTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new DictTypeTableDef("", "dict_type", alias));
    }

}

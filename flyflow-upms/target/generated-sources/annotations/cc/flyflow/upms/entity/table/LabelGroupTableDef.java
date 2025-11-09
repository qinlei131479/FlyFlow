package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class LabelGroupTableDef extends TableDef {

    /**
     * 标签组

 @author Vincent
 @since 2023-07-06
     */
    public static final LabelGroupTableDef LABEL_GROUP = new LabelGroupTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 唯一编码
     */
    public final QueryColumn KEY = new QueryColumn(this, "key_col");

    /**
     * 名字
     */
    public final QueryColumn NAME = new QueryColumn(this, "name_col");

    /**
     * 岗位状态 1正常2禁用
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
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, KEY, NAME, STATUS, TENANT_ID, CREATE_TIME, UPDATE_TIME};

    public LabelGroupTableDef() {
        super("", "label_group");
    }

    private LabelGroupTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public LabelGroupTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new LabelGroupTableDef("", "label_group", alias));
    }

}

package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class LabelTableDef extends TableDef {

    /**
     * 标签

 @author Vincent
 @since 2023-07-06
     */
    public static final LabelTableDef LABEL = new LabelTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 唯一编码
     */
    public final QueryColumn KEY = new QueryColumn(this, "key_col");

    /**
     * 名字
     */
    public final QueryColumn NAME = new QueryColumn(this, "name_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 标签组key
     */
    public final QueryColumn LABEL_GROUP_KEY = new QueryColumn(this, "label_group_key_col");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, KEY, NAME, TENANT_ID, CREATE_TIME, UPDATE_TIME, LABEL_GROUP_KEY};

    public LabelTableDef() {
        super("", "label");
    }

    private LabelTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public LabelTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new LabelTableDef("", "label", alias));
    }

}

package cc.flyflow.upms.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class UserTableDef extends TableDef {

    /**
     * <p>
 用户表
 </p>

 @author Vincent
 @since 2023-07-06
     */
    public static final UserTableDef USER = new UserTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 拼音, 首字母缩写
     */
    public final QueryColumn PY = new QueryColumn(this, "py_col");

    /**
     * 用户名
     */
    public final QueryColumn NAME = new QueryColumn(this, "name_col");

    /**
     * 邮箱
     */
    public final QueryColumn EMAIL = new QueryColumn(this, "email_col");

    /**
     * 手机号
     */
    public final QueryColumn PHONE = new QueryColumn(this, "phone_col");

    /**
     * 拼音  全拼
     */
    public final QueryColumn PINYIN = new QueryColumn(this, "pinyin_col");

    public final QueryColumn STATUS = new QueryColumn(this, "status_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 直属领导id
     */
    public final QueryColumn PARENT_ID = new QueryColumn(this, "parent_id_col");

    /**
     * 登录密码
     */
    public final QueryColumn PASSWORD = new QueryColumn(this, "password_col");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    /**
     * 头像url
     */
    public final QueryColumn AVATAR_URL = new QueryColumn(this, "avatar_url_col");

    /**
     * 是否是钉钉账号，只有钉钉账号才会给钉钉发消息
     */
    public final QueryColumn DD_ACCOUNT = new QueryColumn(this, "is_dd_account_col");

    /**
     * 是否是飞书账号，只有飞书账号才会给飞书发消息
     */
    public final QueryColumn FS_ACCOUNT = new QueryColumn(this, "is_fs_account_col");

    /**
     * 是否是企微账号，只有企微账号才会给企微发消息
     */
    public final QueryColumn QW_ACCOUNT = new QueryColumn(this, "is_qw_account_col");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 登录密码校验key
     */
    public final QueryColumn PASSWORD_KEY = new QueryColumn(this, "password_key_col");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, PY, NAME, EMAIL, PHONE, PINYIN, STATUS, PARENT_ID, PASSWORD, TENANT_ID, AVATAR_URL, DD_ACCOUNT, FS_ACCOUNT, QW_ACCOUNT, CREATE_TIME, UPDATE_TIME, PASSWORD_KEY};

    public UserTableDef() {
        super("", "user");
    }

    private UserTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public UserTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new UserTableDef("", "user", alias));
    }

}

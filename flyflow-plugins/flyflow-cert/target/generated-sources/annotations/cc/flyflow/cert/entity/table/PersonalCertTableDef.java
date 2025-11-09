package cc.flyflow.cert.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class PersonalCertTableDef extends TableDef {

    /**
     * 个人签章证书

 @author Vincent
 @since 2023-07-06
     */
    public static final PersonalCertTableDef PERSONAL_CERT = new PersonalCertTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 文件内容
     */
    public final QueryColumn PFX = new QueryColumn(this, "pfx_col");

    /**
     * 证书序列化
     */
    public final QueryColumn CERT_SN = new QueryColumn(this, "cert_sn_col");

    /**
     * 用户id
     */
    public final QueryColumn USER_ID = new QueryColumn(this, "user_id_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    /**
     * 证书唯一编码
     */
    public final QueryColumn UNIQUE_CODE = new QueryColumn(this, "unique_code_col");

    public final QueryColumn UPDATE_TIME = new QueryColumn(this, "update_time");

    /**
     * 证书主题
     */
    public final QueryColumn CERT_SUBJECT = new QueryColumn(this, "cert_subject_col");

    /**
     * 证书密码
     */
    public final QueryColumn CERT_PASSWORD = new QueryColumn(this, "cert_password_col");

    /**
     * 证书生效结束日期
     */
    public final QueryColumn EFFECT_END_TIME = new QueryColumn(this, "effect_end_time_col");

    /**
     * 证书生效开始日期
     */
    public final QueryColumn EFFECT_START_TIME = new QueryColumn(this, "effect_start_time_col");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, CERT_SN, USER_ID, TENANT_ID, CREATE_TIME, UNIQUE_CODE, UPDATE_TIME, CERT_SUBJECT, CERT_PASSWORD, EFFECT_END_TIME, EFFECT_START_TIME};

    public PersonalCertTableDef() {
        super("", "personal_cert");
    }

    private PersonalCertTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public PersonalCertTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new PersonalCertTableDef("", "personal_cert", alias));
    }

}

package cc.flyflow.cert.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class CorpCertTableDef extends TableDef {

    /**
     * 企业签章

 @author Vincent
 @since 2023-07-06
     */
    public static final CorpCertTableDef CORP_CERT = new CorpCertTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    /**
     * 文件内容
     */
    public final QueryColumn PFX = new QueryColumn(this, "pfx_col");

    /**
     * 印章图片地址
     */
    public final QueryColumn URL = new QueryColumn(this, "url_col");

    /**
     * 类型 1生成2上传
     */
    public final QueryColumn TYPE = new QueryColumn(this, "type_col");

    public final QueryColumn ADMIN = new QueryColumn(this, "admin_col");

    /**
     * 证书序列化
     */
    public final QueryColumn CERT_SN = new QueryColumn(this, "cert_sn_col");

    /**
     * 印章管理员id
     */
    public final QueryColumn ADMIN_ID = new QueryColumn(this, "admin_id_col");

    public final QueryColumn DEL_FLAG = new QueryColumn(this, "del_flag");

    /**
     * 印章顶部文字
     */
    public final QueryColumn TOP_TEXT = new QueryColumn(this, "top_text_col");

    /**
     * 企业名称
     */
    public final QueryColumn CORP_NAME = new QueryColumn(this, "corp_name_col");

    /**
     * 印章类型
     */
    public final QueryColumn SEAL_TYPE = new QueryColumn(this, "seal_type_col");

    public final QueryColumn TENANT_ID = new QueryColumn(this, "tenant_id");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    /**
     * 印章中间文字
     */
    public final QueryColumn MIDDLE_TEXT = new QueryColumn(this, "middle_text_col");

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
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, URL, TYPE, ADMIN, CERT_SN, ADMIN_ID, TOP_TEXT, CORP_NAME, SEAL_TYPE, TENANT_ID, CREATE_TIME, MIDDLE_TEXT, UNIQUE_CODE, UPDATE_TIME, CERT_SUBJECT, CERT_PASSWORD, EFFECT_END_TIME, EFFECT_START_TIME};

    public CorpCertTableDef() {
        super("", "corp_cert");
    }

    private CorpCertTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public CorpCertTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new CorpCertTableDef("", "corp_cert", alias));
    }

}

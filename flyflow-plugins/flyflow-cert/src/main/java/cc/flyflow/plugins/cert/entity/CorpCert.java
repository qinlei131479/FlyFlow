package cc.flyflow.plugins.cert.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.inner.api.entity.typehandler.NodeUserListFieldTypeHandler;
import cc.flyflow.outer.api.dto.form.NodeUser;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 *
 * 企业签章
 *
 * @author: xiaoge
 * @since 2023-07-06
 */

@Schema(description = "企业签章")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Table(value = "corp_cert", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class CorpCert extends BaseEntity {
    /**
     * 印章类型
     */
    @Schema(description = "印章类型")
    @com.mybatisflex.annotation.Column("seal_type_col")
    private String sealType;
    /**
     * 印章管理员id
     */
    @Schema(description = "印章管理员id")
    @com.mybatisflex.annotation.Column("admin_id_col")
    private String adminId;
    /**
     * 企业名称
     */
    @com.mybatisflex.annotation.Column("corp_name_col")
    private String corpName;


    @com.mybatisflex.annotation.Column(value = "admin_col", typeHandler = NodeUserListFieldTypeHandler.class)
    private List<NodeUser> admin;

    /**
     * 印章顶部文字
     */
    @Schema(description = "印章顶部文字")
    @com.mybatisflex.annotation.Column("top_text_col")
    private String topText;
    /**
     * 类型 1生成2上传
     */
    @com.mybatisflex.annotation.Column("type_col")
    private Integer type;
    /**
     * 印章中间文字
     */
    @Schema(description = "印章中间文字")
    @com.mybatisflex.annotation.Column("middle_text_col")
    private String middleText;
    /**
     * 证书主题
     */

    @Schema(description = "证书主题")
    @com.mybatisflex.annotation.Column("cert_subject_col")
    private String certSubject;
    /**
     * 证书密码
     */
    @Schema(description = "证书密码")
    @com.mybatisflex.annotation.Column("cert_password_col")
    private String certPassword;

    /**
     * 证书唯一编码
     */
    @Schema(description = "证书唯一编码")
    @com.mybatisflex.annotation.Column("unique_code_col")
    private String uniqueCode;

    /**
     * 证书序列化
     */
    @Schema(description = "证书序列化")
    @com.mybatisflex.annotation.Column("cert_sn_col")
    private String certSn;
    /**
     * 文件内容
     */
    @Schema(description = "文件内容")
    @com.mybatisflex.annotation.Column(value = "pfx_col", isLarge = true)
    private String pfx;

    /**
     * 证书生效开始日期
     */
    @Schema(description = "证书生效开始日期")
    @com.mybatisflex.annotation.Column("effect_start_time_col")
    private Date effectStartTime;

    /**
     * 证书生效结束日期
     */
    @Schema(description = "证书生效结束日期")
    @com.mybatisflex.annotation.Column("effect_end_time_col")
    private Date effectEndTime;
    /**
     * 印章图片地址
     */
    @com.mybatisflex.annotation.Column("url_col")
    private String url;


}

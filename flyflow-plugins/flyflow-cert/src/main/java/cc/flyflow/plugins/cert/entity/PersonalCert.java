package cc.flyflow.plugins.cert.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 *
 * 个人签章证书
 *
 * @author: xiaoge
 * @since 2023-07-06
 */

@Schema(description = "个人签章证书")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Table(value = "personal_cert", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class PersonalCert extends BaseEntity {

    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;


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


}

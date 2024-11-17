package cc.flyflow.biz.entity;

import cc.flyflow.biz.config.InsertEntityListener;
import cc.flyflow.biz.config.UpdateEntityListener;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 用户证书
 */
@Schema(description = "用户证书")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "user_cert",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
public class UserCert extends BaseEntity {


    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;

    /**
     * 失效日期
     */
    @Schema(description = "失效日期")
    @com.mybatisflex.annotation.Column("expire_date_col")
    private Date expireDate;
    /**
     * 证书
     */
    @Schema(description = "证书")
    @com.mybatisflex.annotation.Column("content_col")
    private byte[] content;
    /**
     * 证书密码
     */
    @Schema(description = "证书密码")
    @com.mybatisflex.annotation.Column("password_col")
    private String password;
}

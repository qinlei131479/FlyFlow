package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 签名url记录表
 * </p>
 *
 * @author Vincent
 * @since 2023-10-24
 */

@Schema(description = "<p> 签名url记录表 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "signature_record", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class SignatureRecord extends BaseEntity {


    /**
     * 签名图片url
     */

    @Schema(description = "签名图片url")
    @com.mybatisflex.annotation.Column("url_col")
    private String url;

    /**
     * 用户
     */

    @Schema(description = "用户")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;


}

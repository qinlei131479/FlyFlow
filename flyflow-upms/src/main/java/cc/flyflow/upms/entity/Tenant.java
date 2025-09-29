package cc.flyflow.upms.entity;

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
 * 租户
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 租户 </p>")
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "tenant", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class Tenant extends BaseEntity {


    /**
     * 名称
     */
    @Schema(description = "名称")
    @com.mybatisflex.annotation.Column("name_col")
    private String name;


    /**
     * 管理员id
     */
    @Schema(description = "管理员id")
    @com.mybatisflex.annotation.Column("admin_id_col")
    private String adminId;
    @Schema(hidden = true)
    @com.mybatisflex.annotation.Column("admin_name_col")
    private String adminName;


    @Schema(hidden = true)
    @com.mybatisflex.annotation.Column("status_col")
    private Integer status;
    /**
     * 管理员手机号
     */
    @Schema(description = "管理员手机号")
    @com.mybatisflex.annotation.Column("admin_phone_col")
    private String adminPhone;
    /**
     * 默认的外部任务对接人id
     */
    @com.mybatisflex.annotation.Column("default_external_task_recipient_id_col")
    private String defaultExternalTaskRecipientId;
    /**
     * 默认的外部任务对接人信息  包括id和姓名
     */
    @com.mybatisflex.annotation.Column("default_external_task_recipient_content_col")
    private String defaultExternalTaskRecipientContent;
}

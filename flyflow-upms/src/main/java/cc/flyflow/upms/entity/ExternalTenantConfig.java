package cc.flyflow.upms.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.outer.api.constants.StatusEnum;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 外部租户配置
 * </p>
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "<p> 外部租户配置 </p>")
@Getter
@Setter
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Table(value = "external_tenant_config", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
public class ExternalTenantConfig extends BaseEntity {


    /**
     * 外部租户id
     */
    @Schema(description = "外部租户id")
    @com.mybatisflex.annotation.Column("external_tenant_id_col")
    private String externalTenantId;


    /**
     * 1启用0禁用
     * 状态 {@link StatusEnum}
     */
    @Schema(description = "1启用0禁用 状态 {@link cc.flyflow.common.constants.StatusEnum}")
    @com.mybatisflex.annotation.Column("status_col")
    private Integer status;

    /**
     * 外部任务对接人id
     */
    @Schema(description = "外部任务对接人id")
    @com.mybatisflex.annotation.Column("task_recipient_id_col")
    private String taskRecipientId;
    /**
     * 外部对接人信息
     */
    @Schema(description = "外部对接人信息")
    @com.mybatisflex.annotation.Column("task_recipient_info_col")
    private String taskRecipientInfo;
}

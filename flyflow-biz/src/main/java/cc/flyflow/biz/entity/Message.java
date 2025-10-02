package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.inner.api.entity.typehandler.BoolFieldTypeHandler;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 通知消息
 * </p>
 *
 * @author Vincent
 * @since 2023-07-25
 */
@Schema(description = "<p> 通知消息 </p>")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "message", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class Message extends BaseEntity {


    /**
     * 类型
     */
    @Schema(description = "类型")
    @com.mybatisflex.annotation.Column("type_col")
    private String type;

    /**
     * 是否已读
     */
    @Schema(description = "是否已读")
    @com.mybatisflex.annotation.Column(value = "readed_col", typeHandler = BoolFieldTypeHandler.class)
    private Boolean readed;

    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;

    /**
     * 业务唯一id
     */
    @Schema(description = "业务唯一id")
    @com.mybatisflex.annotation.Column("biz_unique_id_col")
    private String bizUniqueId;

    /**
     * 消息参数
     */
    @Schema(description = "消息参数")
    @com.mybatisflex.annotation.Column("param_col")
    private String param;

    /**
     * 消息内容
     */
    @Schema(description = "消息内容")
    @com.mybatisflex.annotation.Column("content_col")
    private String content;

    /**
     * 消息头
     */
    @Schema(description = "消息头")
    @com.mybatisflex.annotation.Column("title_col")
    private String title;

    /**
     * 流程id
     */
    @Schema(description = "流程id")
    @com.mybatisflex.annotation.Column("flow_id_col")
    private String flowId;

    /**
     * 流程实例id
     */
    @Schema(description = "流程实例id")
    @com.mybatisflex.annotation.Column("process_instance_id_col")
    private String processInstanceId;

    /**
     * 流程所属租户id
     */
    @com.mybatisflex.annotation.Column("process_tenant_id_col")
    private String processTenantId;


}

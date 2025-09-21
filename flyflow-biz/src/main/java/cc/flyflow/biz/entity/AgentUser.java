package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import com.mybatisflex.annotation.Table;
import cc.flyflow.inner.api.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 代理用户
 * @author Vincent
 * @since 2023-07-06
 */

@Schema(description = "代理用户")
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "agent_user",onInsert = InsertEntityListener.class,onUpdate = UpdateEntityListener.class)
public class AgentUser extends BaseEntity {

    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;
    /**
     * 前端传递的回显信息
     */
    @com.mybatisflex.annotation.Column("user_content_col")
    private String userContent;


    /**
     * 代理人用户id
     */
    @Schema(description = "代理人用户id")
    @com.mybatisflex.annotation.Column("target_user_id_col")
    private String targetUserId;
    /**
     * 前端传递的回显信息
     */
    @com.mybatisflex.annotation.Column("target_user_content_col")
    private String targetUserContent;
    /**
     * 生效开始日期
     */
    @Schema(description = "生效开始日期")
    @com.mybatisflex.annotation.Column("start_date_col")
    private Date startDate;
    /**
     * 生效结束日期
     */
    @Schema(description = "生效结束日期")
    @com.mybatisflex.annotation.Column("end_date_col")
    private Date endDate;


    @com.mybatisflex.annotation.Column("status_col")
    private Integer status;

}

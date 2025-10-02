package cc.flyflow.biz.entity;

import cc.flyflow.inner.api.config.InsertEntityListener;
import cc.flyflow.inner.api.config.UpdateEntityListener;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.inner.api.entity.typehandler.BoolFieldTypeHandler;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * api访问日志
 */
@Getter
@Setter
@Accessors(chain = true)
@Table(value = "api_log", onInsert = InsertEntityListener.class, onUpdate = UpdateEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class ApiLog extends BaseEntity {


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

    @Schema(hidden = true)
    @com.mybatisflex.annotation.Column("node_id_col")
    private String nodeId;


    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @com.mybatisflex.annotation.Column("user_id_col")
    private String userId;

    /**
     * 任务id
     */
    @Schema(description = "任务id")
    @com.mybatisflex.annotation.Column("task_id_col")
    private String taskId;

    /**
     * 流程唯一标识
     */
    @Column("unique_id_col")
    private String uniqueId;

    /**
     * 标题
     */
    @Column("title_col")
    private String title;

    /**
     * 描述
     */
    @Column("desc_col")
    private String desc;

    /**
     * ip
     */
    @Column("ip_col")
    private String ip;

    /**
     * 操作系统
     */
    @Column("os_col")
    private String os;


    /**
     * 操作系统版本
     */
    @Column("os_version_col")
    private String osVersion;

    /**
     * 浏览器版本
     */
    @Column("browser_name_col")
    private String browserName;

    /**
     * 是否成功了
     */
    @Column(value = "success_col", typeHandler = BoolFieldTypeHandler.class)
    private Boolean success;
    /**
     * 链路追踪id
     */
    @Column("trace_id_col")
    private String traceId;

    /**
     * 平台名称
     */
    @Column("platform_name_col")
    private String platformName;


}

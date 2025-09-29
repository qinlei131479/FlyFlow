package cc.flyflow.outer.api.dto.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 执行人异常记录
 *
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "执行人异常记录")
@Getter
@Setter
@Accessors(chain = true)
public class ProcessInstanceAssignUserExceptionRecordParamDto {
    /**
     * 业务类型
     */
    @Schema(description = "业务类型")
    private Integer bizType;

    /**
     * 流程id
     */
    @Schema(description = "流程id")
    private String flowId;

    /**
     * 流程实例id
     */
    @Schema(description = "流程实例id")
    private String processInstanceId;


    @Schema(hidden = true)
    private String nodeId;

    /**
     * 节点唯一id
     */
    private String nodeUniqueId;
    /**
     *  用户id
     */
    @Schema(description = "用户id")
    private String userId;



    /**
     * 执行id
     */
    @Schema(description = "执行id")
    private String parentExecutionId;

    /**
     *  任务id
     */
    @Schema(description = "任务id")
    private String taskId;



    /**
     * 流程所属租户id
     */
    @Schema(description = "流程所属租户id")
    private String processTenantId;
    private String tenantId;
    /**
     * 流程唯一id
     */
    @Schema(description = "流程唯一id")
    private String flowUniqueId;
    /**
     * 节点类型
     */
    @Schema(description = "节点类型")
    private Integer type;
    /**
     * 描述内容
     */
    @Schema(description = "描述内容")
    private String content;
    /**
     * 关联用户di
     */
    @Schema(description = "关联用户di")
    private String targetUserId;


}

package cc.flyflow.outer.api.dto.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 任务完成参数对象
 *
 */

@Schema(description = "任务完成参数对象")
@Data
public class QueryTaskAssigneeDto {

    /**
     * 是否包含空的执行人的任务
     */
    private Boolean containEmptyAssignee;

    /**
     * 实例id
     */

    @Schema(description = "实例id")
    private String processInstanceId;


    /**
     * 节点id
     */

    @Schema(description = "节点id")
    private String nodeId;

    /**
     * 执行id
     */

    @Schema(description = "执行id")
    private String executionId;
    /**
     * 节点层面的执行id
     */
    private String parentExecutionId;


}

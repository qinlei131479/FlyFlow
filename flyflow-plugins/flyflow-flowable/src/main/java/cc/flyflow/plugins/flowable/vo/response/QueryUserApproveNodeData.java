package cc.flyflow.plugins.flowable.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @className: QueryUserApproveNodeData
 * @author: xiaoge
 * @date: 2025/9/30 14:06
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode
public class QueryUserApproveNodeData {
    /**
     * 执行人
     */

    @Schema(description = "执行人")
    private String assign;
    /**
     * 执行id
     */

    @Schema(description = "执行id")
    private String executionId;
    /**
     * 节点id
     */

    @Schema(description = "节点id")
    private String nodeId;
    /**
     * 任务名称
     */

    @Schema(description = "任务名称")
    private String taskName;
    /**
     * 节点唯一id
     */
    private String mainNodeUniqueId;
}

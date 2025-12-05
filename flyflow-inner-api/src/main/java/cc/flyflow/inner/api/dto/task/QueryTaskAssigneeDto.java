package cc.flyflow.inner.api.dto.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 任务完成参数对象
 *
 * @author xiaoge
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
     * 流程实例id 批量查询
     */
    private List<String> processInstanceIdList;

    /**
     * 节点id
     */

    @Schema(description = "节点id")
    private String activityId;


    /**
     * 节点的唯一id
     */
    private String nodeUniqueId;


}

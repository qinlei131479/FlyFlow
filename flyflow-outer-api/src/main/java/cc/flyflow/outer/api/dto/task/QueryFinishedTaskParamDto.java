package cc.flyflow.outer.api.dto.task;

import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.form.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @className: QueryFinishedTaskParamDto
 * @author: xiaoge
 * @date: 2025/6/29 1:22
 * @Version: 1.0
 * @description:
 */
@Data
public class QueryFinishedTaskParamDto extends PageQueryDto {

    /**
     * 任务结束时间
     */
    private List<String> taskEndTime;
    /**
     * 任务开始时间
     */
    private List<String> taskStartTime;
    /**
     * 流程开始时间
     */
    private List<String> processStartTime;
    /**
     * 发起人集合
     */

    @Schema(description = "发起人集合")
    private List<NodeUser> startUser;

    /**
     * 流程名称
     */
    private String flowName;
    /**
     * 节点id
     */
    private String nodeId;
    /**
     * 当前用户id
     */
    private String currentUserId;
    /**
     * 流程编码
     */
    private String processBizCode;
}

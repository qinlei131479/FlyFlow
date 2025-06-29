package cc.flyflow.common.dto;

import cc.flyflow.common.dto.flow.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/8/10 0:16
 */
@Data
public class TodoTaskQueryParamDto extends PageQueryDto{
    /**
     * 流程名称
     */
    private String flowName;
    /**
     * 发起人
     */
    private List<NodeUser> startUser;
    /**
     * 发起时间
     */
    private List<String> taskStartTime;
    /**
     * 流程开始时间
     */
    private List<String> processStartTime;
    /**
     * 任务执行人
     */
    @Schema(description = "任务执行人")
    private String assign;
    /**
     * 节点id
     */
    private String nodeId;

}

package cc.flyflow.outer.api.dto;

import cc.flyflow.outer.api.dto.form.NodeUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/8/10 0:16
 */
@Data
public class TodoTaskQueryParamDto extends PageQueryDto {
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
    /**
     * 流程编码
     */
    private String processBizCode;

}

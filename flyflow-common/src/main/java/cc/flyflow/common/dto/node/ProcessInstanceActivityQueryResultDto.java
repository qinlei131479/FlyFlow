package cc.flyflow.common.dto.node;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.Map;

/**
 * 流程节点记录
 */

@Schema(description = "流程节点记录")
@Data
public class ProcessInstanceActivityQueryResultDto {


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

    /**
     * 本地变量
     */
    private Map<String,Object> localVariables;


    /**
     * 节点id
     */

    @Schema(description = "节点id")
    private String nodeId;

    /**
     * 上级节点id
     */

    @Schema(description = "上级节点id")
    private String parentNodeId;


    /**
     * 节点类型
     */

    @Schema(description = "节点类型")
    private Integer nodeType;

    /**
     * 执行id
     */

    @Schema(description = "执行id")
    private String executionId;


    /**
     * 节点类型
     */
    private String activityType;

    private Date startDateTime;
    private Date endDateTime;

}

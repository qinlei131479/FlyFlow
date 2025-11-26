package cc.flyflow.outer.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 撤回任务参数对象
 *
 * @author xiaoge
 */

@Schema(description = "撤回任务参数对象")
@Data
public class RevokeTaskParamDto {



    /**
     * 实例id
     */

    @Schema(description = "实例id")
    private String processInstanceId;



    /**
     * 节点id
     */

    @Schema(description = "节点id")
    private String nextMainNodeId;


    /**
     * 当前完成任务的节点id
     */

    @Schema(description = "当前完成任务的节点id")
    private String currentMainNodeId;
    /**
     * 下级节点id集合
     * 即处理中的节点
     */

    @Schema(description = "下级节点id集合 即处理中的节点")
    private List<String> nextNodeIdList;
    /**
     * 下级任务id集合
     */
    @Schema(description = "下级任务id集合")
    private List<String> nextTaskIdList;



}

package cc.flyflow.inner.api.dto.request.contract;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 *
 * 用户签署合同任务参数
 *
 * @author xiaoge
 * @since 2023-07-06
 */
@Schema(description = "用户签署合同任务参数")
@Getter
@Setter
@Accessors(chain = true)
public class SignContractTaskParam {


    /**
     * 任务id
     */
    @Schema(description = "任务id")
    private String taskId;
    /**
     * 用户id
     */
    @Schema(description = "用户id")
    private String userId;

    /**
     * 流程实例id
     */
    @Schema(description = "流程实例id")
    private String processInstanceId;

    /**
     * 节点唯一id
     */
    @Schema(description = "节点唯一id")
    private String nodeUniqueId;

    /**
     * 主节点唯一id
     */
    private String mainNodeUniqueId;

}

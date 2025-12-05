package cc.flyflow.inner.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 *
 * 用户签署合同记录
 *
 * @author xiaoge
 * @since 2023-07-06
 */
@Schema(description = "用户签署合同记录")
@Getter
@Setter
public class ProcessInstanceSignContractUserRecordDto {

    private String id;

    /**
     * 流程id
     */
    @Schema(description = "流程id")
    private String flowId;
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
     * 节点id
     */
    @Schema(description = "节点id")
    private String nodeId;
    private String mainNodeId;
    /**
     * 任务id
     */
    @Schema(description = "任务id")
    private String taskId;
    /**
     * 节点唯一id
     */
    @Schema(description = "节点唯一id")
    private String nodeUniqueId;
    /**
     * 签署结果  1未签署2已签署3拒签4签署中
     */
    @Schema(description = "签署结果  1未签署2已签署3拒签4签署中")
    private Integer signResult;
    /**
     * 签章类型
     */
    @Schema(description = "签章类型")
    private String sealType;
    /**
     * 签署之后的文件url
     */
    @Schema(description = "签署之后的文件url")
    private String signUrl;

    /**
     * 签署配置
     */
    @Schema(description = "签署配置")
    private String config;


}

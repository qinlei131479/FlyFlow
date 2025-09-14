package cc.flyflow.common.dto.sign_contract;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 *
 * 用户签署合同揭露
 * @author Vincent
 * @since 2023-07-06
 */
@Schema(description = "用户签署合同揭露")
@Getter
@Setter
@Accessors(chain = true)
public class ProcessInstanceSignContractUserRecordDto {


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

    @Schema(hidden = true)
    private String nodeId;
    /**
     * 节点唯一id
     */
    @Schema(description = "节点唯一id")
    private String nodeUniqueId;
    /**
     * 签署结果  1未签署2已签署3拒签
     */
    @Schema(description = "签署结果  1未签署2已签署3拒签")
    private Integer signResult;
    /**
     * 签章类型
     */
    @Schema(description = "签章类型")
    private Integer sealType;

    /**
     * 签署配置
     */
    private String config;



}

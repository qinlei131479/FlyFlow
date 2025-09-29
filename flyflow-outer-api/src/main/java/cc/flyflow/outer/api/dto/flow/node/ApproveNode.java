package cc.flyflow.outer.api.dto.flow.node;

import cc.flyflow.outer.api.dto.flow.node.config.ExpireSetting;
import cc.flyflow.outer.api.dto.flow.node.config.Refuse;
import cc.flyflow.outer.api.dto.flow.node.config.SameAsStarter;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@Data
@JsonTypeName("1")
public class ApproveNode extends HandleNode {

    /**
     * 过期设置
     */

    @Schema(description = "过期设置")
    private ExpireSetting expireSetting;
    /**
     * 审批拒绝时
     */

    @Schema(description = "审批拒绝时")
    private Refuse refuse;

    /**
     * 和发起人一致时
     */

    @Schema(description = "和发起人一致时")
    private SameAsStarter sameAsStarter;

    /**
     * 是否需要签名
     */

    @Schema(description = "是否需要签名")
    private Boolean needSignature;
    /**
     * 是否需要填写审批意见
     */
    private Boolean needApproveDesc = false;
    /**
     * 审批结果回传表单
     */
    private String backFormOfApproveResultConfig;


}

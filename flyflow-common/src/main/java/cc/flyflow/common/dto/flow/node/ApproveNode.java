package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.ExpireSetting;
import cc.flyflow.common.dto.flow.Refuse;
import cc.flyflow.common.dto.flow.SameAsStarter;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@Schema(description = ": TODO")
@Data
@JsonTypeName("1")
public class ApproveNode extends HandleNode {
    private static final long serialVersionUID = 1L;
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
    private Boolean needApproveDesc=false;
    /**
     * 审批结果回传表单
     */
    private String backFormOfApproveResultConfig;
}

package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.*;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@Schema(description = ": TODO")
@Data
@JsonTypeName("1")
public class ApproveNode extends SuperUserNode {
    /**
     * 没有人时处理方式
     */

    @Schema(description = "没有人时处理方式")
    private Nobody nobody;
    /**
     * 和发起人一致时
     */

    @Schema(description = "和发起人一致时")
    private SameAsStarter sameAsStarter;
    /**
     * 审批拒绝时
     */

    @Schema(description = "审批拒绝时")
    private Refuse refuse;
    /**
     * 监听器
     */

    @Schema(description = "监听器")
    private Listener listener;
    /**
     * 操作列表
     */

    @Schema(description = "操作列表")
    private List operList;

    /**
     * 过期设置
     */

    @Schema(description = "过期设置")
    private ExpireSetting expireSetting;
    /**
     * 审批节点--审批人是来自其他审批节点指定 此处存储的就是可以指定的其他审批节点id
     */

    @Schema(description = "审批节点--审批人是来自其他审批节点指定 此处存储的就是可以指定的其他审批节点id")
    private List<Node> fromOtherNodeList;
    /**
     * 是否需要签名
     */

    @Schema(description = "是否需要签名")
    private Boolean needSignature;
    /**
     * 是否需要填写审批意见
     */
    private Boolean needApproveDesc=false;
}

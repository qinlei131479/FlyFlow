package cc.flyflow.inner.api.dto.node;

import cc.flyflow.inner.api.dto.node.config.ExpireSetting;
import cc.flyflow.inner.api.dto.node.config.Nobody;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@JsonTypeName("15")
@Data
public class ClaimNode extends SuperUserNode {

    /**
     * 没有人时处理方式
     */

    @Schema(description = "没有人时处理方式")
    private Nobody nobody;
    /**
     * 过期设置
     */

    @Schema(description = "过期设置")
    private ExpireSetting expireSetting;
    /**
     * 操作列表
     */

    @Schema(description = "操作列表")
    private List<Object> operList;
    /**
     * 审批节点--审批人是来自其他审批节点指定 此处存储的就是可以指定的其他审批节点id
     */

    @Schema(description = "审批节点--审批人是来自其他审批节点指定 此处存储的就是可以指定的其他审批节点id")
    private List<Node> fromOtherNodeList;


}

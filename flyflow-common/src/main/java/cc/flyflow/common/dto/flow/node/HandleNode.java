package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.Listener;
import cc.flyflow.common.dto.flow.Nobody;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.IOException;
import java.io.Serial;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@Schema(description = ": TODO")
@Data
@JsonTypeName("17")
public class HandleNode extends SuperUserNode {
    private static final long serialVersionUID = 1L;
    /**
     * 没有人时处理方式
     */

    @Schema(description = "没有人时处理方式")
    private Nobody nobody;

    /**
     * 操作列表
     */

    @Schema(description = "操作列表")
    private List<Object> operList;
    /**
     * 监听器
     */

    @Schema(description = "监听器")
    private Listener listener;


    /**
     * 审批节点--审批人是来自其他审批节点指定 此处存储的就是可以指定的其他审批节点id
     */

    @Schema(description = "审批节点--审批人是来自其他审批节点指定 此处存储的就是可以指定的其他审批节点id")
    private List<Node> fromOtherNodeList;

    @Serial
    private void writeObject(java.io.ObjectOutputStream stream)
            throws IOException {
        stream.defaultWriteObject();
    }

    @Serial
    private void readObject(java.io.ObjectInputStream stream)
            throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
    }



}

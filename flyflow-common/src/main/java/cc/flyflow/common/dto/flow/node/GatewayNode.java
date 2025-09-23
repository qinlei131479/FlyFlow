package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.Node;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.IOException;
import java.io.Serial;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 22:48
 */
@Schema(description = ": TODO")
@Data
public class GatewayNode extends Node {
    private static final long serialVersionUID = 1L;
    /**
     * 条件
     */
    @Schema(description = "条件")
    private List<Node> conditionNodes;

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

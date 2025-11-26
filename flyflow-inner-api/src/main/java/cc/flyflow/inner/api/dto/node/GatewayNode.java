package cc.flyflow.inner.api.dto.node;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/4/3 22:48
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@Data
public class GatewayNode extends Node {

    /**
     * 条件
     */
    @Schema(description = "条件")
    private List<Node> conditionNodes;


}

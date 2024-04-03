package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.Node;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@Data
public class CommentNode extends Node {




    @ApiModelProperty(hidden = true)
    private Object value;
}

package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.Node;
import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@JsonTypeName("-3")
@Data
public class CommentNode extends Node {
    private static final long serialVersionUID = 1L;



    private Object value;
}

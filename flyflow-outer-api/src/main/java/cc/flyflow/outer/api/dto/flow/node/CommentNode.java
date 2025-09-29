package cc.flyflow.outer.api.dto.flow.node;

import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@JsonTypeName("-3")
@Data
public class CommentNode extends Node {




    private Object value;

}

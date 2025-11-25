package cc.flyflow.inner.api.dto.node;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@JsonTypeName("10")
@Data
public class RouteNode extends Node {
    /**
     * 路由节点中用到了--分支跳转
     */
    @Schema(description = "路由节点中用到了--分支跳转")
    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type", defaultImpl = EmptyNode.class)
    private List<EmptyNode> list;


}

package cc.flyflow.common.dto.flow.node;

import cc.flyflow.common.dto.flow.Node;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/3 16:56
 */
@JsonTypeName("10")
@Data
public class RouteNode extends Node {
    /**
     * 路由节点中用到了--分支跳转
     */
    @ApiModelProperty("路由节点中用到了--分支跳转")
    private List<EmptyNode> list;



}

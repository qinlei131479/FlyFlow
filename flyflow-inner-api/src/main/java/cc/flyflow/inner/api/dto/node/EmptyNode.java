package cc.flyflow.inner.api.dto.node;

import cc.flyflow.outer.api.dto.flow.GroupCondition;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/4/3 16:56
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = ": TODO")
@JsonTypeName("3")
@Data
public class EmptyNode extends Node {

    /**
     * 路由节点中用到了 指跳转到的节点id
     */

    @Schema(description = "路由节点中用到了 指跳转到的节点id")
    private String nodeId;
    /**
     * false:或|| true： 且&&
     */

    @Schema(description = "false:或|| true： 且&&")
    private Boolean mode;
    /**
     * 条件组之间的关系
     */

    @Schema(description = "条件组之间的关系")
    private Boolean groupRelationMode;
    /**
     * 优先级
     */

    @Schema(description = "优先级")
    private Integer priorityLevel;

    /**
     * 检查类型  false表示页面静态检查  true表示远程检查
     */
    private Boolean checkFrom = false;
    /**
     * 远程配置
     */
    private HttpSetting remote;


    @Schema(hidden = true)
    private  List<Map<Object,Object>> groupRelation;

    /**
     * 条件列表
     */

    @Schema(description = "条件列表")
    private List<GroupCondition> conditionList;


}

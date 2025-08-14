package cc.flyflow.common.dto.flow;

import cc.flyflow.common.config.NodeJacksonTypeIdResolver;
import cc.flyflow.common.constants.NodeTypeEnum;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.databind.annotation.JsonTypeIdResolver;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 节点对象
 */

@Schema(description = "节点对象")
@JsonTypeInfo(use = JsonTypeInfo.Id.CUSTOM,property = "type",defaultImpl = Node.class
        ,visible = true)
@JsonTypeIdResolver(NodeJacksonTypeIdResolver.class)
@Data
@JsonTypeName("-1")
public class Node implements Cloneable, Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 节点唯一id
     */

    @Schema(description = "节点唯一id")
    private String id;
    /**
     * 节点的顺序
     *
     */
    @Schema(description = "节点的顺序")
    private Integer ord;
    /**
     * 标记前缀 用来区分分支的
     * 同一个分支下的节点 前缀一样
     * 如果a的节点前缀包含b的节点前缀，则b是a的分支外的上级节点
     */
    @Schema(description = "标记前缀 用来区分分支的 同一个分支下的节点 前缀一样 如果a的节点前缀包含b的节点前缀，则b是a的分支外的上级节点")
    private String nodePrefix;


    /**
     * 执行id
     */

    @Schema(description = "执行id")
    private String executionId;
    /**
     * 节点唯一id
     */
    private String nodeUniqueId;

    /**
     * 临时id
     */

    @Schema(description = "临时id")
    private String tempId;
    /**
     * 上级id
     */

    @Schema(description = "上级id")
    private String parentId;
    /**
     * 头部id 用户处理创建流程时用
     */

    @Schema(description = "头部id 用户处理创建流程时用")
    private String headId;
    /**
     * 尾部id 用户处理创建流程时用
     */

    @Schema(description = "尾部id 用户处理创建流程时用")
    private String tailId;
    /**
     * 提示内容
     */

    @Schema(description = "提示内容")
    private String placeHolder;

    /**
     * 节点类型 {@link NodeTypeEnum}
     */

    @Schema(description = "节点类型 {@link NodeTypeEnum}")
    private Integer type;

    /**
     * 节点名称
     */

    @Schema(description = "节点名称")
    private String nodeName;
    /**
     * 是否错误
     */

    @Schema(description = "是否错误")
    private Boolean error;

    /**
     * 子节点
     */

    @Schema(description = "子节点")
    private Node childNode;












    /**
     * 在渲染流程节点显示是，如果是true表示被标记了 不能再次被标记，即使没有执行id
     */
    @Schema(description = "在渲染流程节点显示是，如果是true表示被标记了 不能再次被标记，即使没有执行id")
    private boolean remarkedAtNodeShow = false;



    //以下几个字段 是配置logicflow流程图使用的 非业务字段
    @Schema(description = "以下几个字段 是配置logicflow流程图使用的 非业务字段")
    private Integer xPosition;
    @Schema(hidden = true)
    private Integer yPosition;
    @Schema(hidden = true)
    private Integer containBranchNum;
    @Schema(hidden = true)
    private Integer containNodeNum;

    //是否是分支节点
    @Schema(description = "是否是分支节点")
    private Boolean markIsBranchNode;
}

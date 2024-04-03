package cc.flyflow.common.dto.flow;

import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.dto.flow.node.*;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 节点对象
 */

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME,property = "type",defaultImpl = NullNode.class
        ,visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value= NullNode.class,name = "-999"),
        @JsonSubTypes.Type(value= CommentNode.class,name = "-3"),
        @JsonSubTypes.Type(value= MergeGatewayNode.class,name = "-2"),
        @JsonSubTypes.Type(value= EndNode.class,name = "-1"),
        @JsonSubTypes.Type(value= RootNode.class,name = "0"),
        @JsonSubTypes.Type(value= ApproveNode.class,name = "1"),
        @JsonSubTypes.Type(value= CopyNode.class,name = "2"),
        @JsonSubTypes.Type(value= EmptyNode.class,name = "3"),
        @JsonSubTypes.Type(value= ExclusiveGatewayNode.class,name = "4"),
        @JsonSubTypes.Type(value= ParallelGatewayNode.class,name = "5"),
        @JsonSubTypes.Type(value= TriggerNode.class,name = "6"),
        @JsonSubTypes.Type(value= DelayNode.class,name = "7"),
        @JsonSubTypes.Type(value= ExclusiveGatewayNode.class,name = "8"),
        @JsonSubTypes.Type(value= SubProcessNode.class,name = "9"),
        @JsonSubTypes.Type(value= RouteNode.class,name = "10"),
        @JsonSubTypes.Type(value= TriggerNode.class,name = "11"),
        @JsonSubTypes.Type(value= SignContractNode.class,name = "12"),
})
@ApiModel(description = "节点对象")
@Data
public class Node implements Cloneable, Serializable {
    /**
     * 节点唯一id
     */
    @ApiModelProperty("节点唯一id")
    private String id;


    /**
     * 执行id
     */
    @ApiModelProperty("执行id")
    private String executionId;

    /**
     * 临时id
     */
    @ApiModelProperty("临时id")
    private String tempId;
    /**
     * 上级id
     */
    @ApiModelProperty("上级id")
    private String parentId;
    /**
     * 头部id 用户处理创建流程时用
     */
    @ApiModelProperty("头部id 用户处理创建流程时用")
    private String headId;
    /**
     * 尾部id 用户处理创建流程时用
     */
    @ApiModelProperty("尾部id 用户处理创建流程时用")
    private String tailId;
    /**
     * 提示内容
     */
    @ApiModelProperty("提示内容")
    private String placeHolder;

    /**
     * 节点类型 {@link NodeTypeEnum}
     */
    @ApiModelProperty("节点类型 {@link NodeTypeEnum}")
    private Integer type;

    /**
     * 节点名称
     */
    @ApiModelProperty("节点名称")
    private String nodeName;
    /**
     * 是否错误
     */
    @ApiModelProperty("是否错误")
    private Boolean error;

    /**
     * 子节点
     */
    @ApiModelProperty("子节点")
    private Node childNode;












    /**
     * 在渲染流程节点显示是，如果是true表示被标记了 不能再次被标记，即使没有执行id
     */
    private boolean remarkedAtNodeShow = false;

}

package cc.flyflow.biz.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 流程连线记录
 */
@Getter
@Setter
@Accessors(chain = true)
public class ProcessInstanceSequenceRecord extends BaseEntity {


    /**
     * 流程id
     */
    @TableField("`flow_id`")
    private String flowId;

    /**
     * 流程实例id
     */
    @TableField("`process_instance_id`")
    private String processInstanceId;


    @TableField("`node_id`")
    private String nodeId;
    /**
     * 流程唯一标识
     */
    @TableField("`flow_unique_id`")
    private String flowUniqueId;


    /**
     * 节点名字
     */
    @TableField("`node_name`")
    private String nodeName;


    /**
     * 执行id
     */
    @TableField("`execution_id`")
    private String executionId;


    /**
     * 来源节点id
     */
    @TableField("`source_node_id`")
    private String sourceNodeId;
    /**
     * 目标节点id
     */
    @TableField("`target_node_id`")
    private String targetNodeId;


    /**
     * 分支的执行顺序
     */
    @TableField("`branch_index`")
    private String branchIndex;




}

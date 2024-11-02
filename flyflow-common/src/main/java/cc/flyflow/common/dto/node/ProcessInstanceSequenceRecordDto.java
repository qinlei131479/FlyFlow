package cc.flyflow.common.dto.node;

import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/2 23:32
 */
@Data
public class ProcessInstanceSequenceRecordDto {




    /**
     * 流程id
     */
    private String flowId;

    /**
     * 流程实例id
     */
    private String processInstanceId;


    private String nodeId;
    /**
     * 流程唯一标识
     */
    private String flowUniqueId;


    /**
     * 节点名字
     */
    private String nodeName;


    /**
     * 执行id
     */
    private String executionId;

    /**
     * 来源节点id
     */
    private String sourceNodeId;
    /**
     * 目标节点id
     */
    private String targetNodeId;


    /**
     * 分支的执行顺序
     */
    private Integer branchIndex;

}

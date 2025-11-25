package cc.flyflow.outer.api.dto;

import lombok.Data;

import java.util.Date;
import java.util.Map;

/**
 * 任务结果对象
 *
 */
@Data
public class TaskResultDto {

    private Boolean currentTask;

    /**
     * 流程id
     */
    private String flowId;
    private String userId;

    /**
     * 所属流程租户id
     */
    private String processTenantId;
    /**
     * 任务租户id
     */
    private String taskTenantId;

    private String nodeId;
    private String mainNodeId;
    private String nodeUniqueId;
    private String mainNodeUniqueId;
    private Integer nodeType;
    private String nodeName;
    /**
     * 过期日期
     */
    private Date dueDate;
    /**
     * 实例id
     */
    private String processInstanceId;
    /**
     * 委派状态
     */
    private String delegationState;
    /**
     * 是否是委派的任务
     */
    private Boolean frontJoinTask;
    /**
     * 是否允许继续委派
     */
    private Boolean delegate;
    /**
     * 所有变量
     */
    private Map<String, Object> variableAll;

}

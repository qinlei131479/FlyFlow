package cc.flyflow.flowable.listeners;

/**
 * @author huiju
 */
public record SaveNodeStartEventParam(String flowId, String processInstanceId, String activityId, String activityName,
                                      String executionId, String tenantId, String parentExecutionId, Integer nodeType,
                                      boolean fromMultiInstanceActivity, String flyflowNodeId, String nodeUniqueId) {
}
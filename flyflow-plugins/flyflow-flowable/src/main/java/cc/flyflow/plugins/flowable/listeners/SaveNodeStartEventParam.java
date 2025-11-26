package cc.flyflow.plugins.flowable.listeners;

/**
 * @author: xiaoge
 */
public record SaveNodeStartEventParam(String flowId, String processInstanceId, String activityId, String activityName,
                                      String executionId, String tenantId, String parentExecutionId, Integer nodeType,
                                      boolean fromMultiInstanceActivity, String mainNodeId, String nodeUniqueId, String mainNodeUniqueId) {
}
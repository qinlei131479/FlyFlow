package cc.flyflow.plugins.flowable.listeners.event_listener_impl;

import cc.flyflow.plugins.flowable.listeners.EventListenerStrategy;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.ApproveNode;
import cc.flyflow.inner.api.dto.node.GroupApproveNode;
import cc.flyflow.inner.api.dto.node.HandleNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Nobody;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.ApproveResultEnum;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.ProcessInstanceAssignUserRecordParamDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEntityEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.APPROVE_NODE_RESULT;

/**
 * 实体删除
 *
 * @author: xiaoge
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class EntityDeletedEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {

        //流程开始了
        Object entity = null;
        if (event instanceof org.flowable.common.engine.impl.event.FlowableEntityEventImpl f) {
            entity = f.getEntity();


        } else if (event instanceof org.flowable.engine.delegate.event.impl.FlowableEntityEventImpl f) {
            entity = f.getEntity();
        }


        if (entity != null) {
            log.info("实例删除了：{}", entity.getClass().getCanonicalName());
            if (entity instanceof org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl e) {
                List<ExecutionEntityImpl> executions = e.getExecutions();
                log.info("实体删除了 exeid：{} 是否是多实例根节点:{} 子执行实例数量:{}", e.getId(), e.isMultiInstanceRoot(),
                        e.getExecutions().size());
                if (e.isMultiInstanceRoot() && executions.isEmpty()) {
                    //多实例任务节点  并且没有子执行实例  说明是没有设置执行人
                    String activityId = e.getActivityId();
                    String activityName = e.getActivityName();
                    String flowId = e.getProcessDefinitionKey();
                    String tenantId = e.getTenantId();
                    String processInstanceId = e.getProcessInstanceId();
                    String executionId = e.getId();

                    log.info("节点删除了 没有执行人:{}", e.getId());
                    FlowElement flowNode = FlowableUtils.getFlowNode(processInstanceId, activityId);

                    String mainNodeId = FlowableUtils.getNodeIdFromExtension(flowNode);

                    Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, tenantId);
                    if (node != null) {
                        {
                            Nobody nobody = null;
                            if (node instanceof HandleNode handleNode) {
                                nobody = handleNode.getNobody();
                            }
                            if (nobody != null && node instanceof ApproveNode) {


                                String handler = nobody.getHandler();

                                if (CharSequenceUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_PASS)) {
                                    //直接通过
                                    e.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                                            ApproveResultEnum.PASS.getValue());

                                }
                                if (CharSequenceUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_REFUSE)) {
                                    //自动拒绝
                                    e.setVariable(CharSequenceUtil.format("{}_{}", node.getId(), APPROVE_NODE_RESULT),
                                            ApproveResultEnum.REFUSE.getValue());
                                }
                            }
                        }
                        if (node instanceof GroupApproveNode groupApproveNode) {

                            //分组审批
                            String uIndex = FlowableUtils.getValueFromExtension(flowNode, FlyFlowConstant.VariableKey.GROUP_APPROVAL_USER_INDEX, null);
                            SuperUserNode superUserNode = groupApproveNode.getGroupUserList().get(Convert.toInt(uIndex));
                            Nobody nobody = superUserNode.getNobody();
                            if (nobody != null) {
                                String handler = nobody.getHandler();

                                if (CharSequenceUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_PASS)) {
                                    //直接通过
                                    e.setVariable(CharSequenceUtil.format("{}_{}_{}", node.getId(), APPROVE_NODE_RESULT,uIndex),
                                            ApproveResultEnum.PASS.getValue());

                                }
                                if (CharSequenceUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_REFUSE)) {
                                    //自动拒绝
                                    e.setVariable(CharSequenceUtil.format("{}_{}_{}", node.getId(), APPROVE_NODE_RESULT,uIndex),
                                            ApproveResultEnum.REFUSE.getValue());
                                }
                            }

                        }

                    }

                    //通知节点结束了


                    RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
                    Map<String, Object> variables = runtimeService.getVariables(executionId);

                    //节点唯一id
                    Object nodeUniqueIdObj = runtimeService.getVariable(executionId,FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);
                    Object mainNodeUniqueIdObj = runtimeService.getVariable(executionId,FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);

                    Assert.notNull(nodeUniqueIdObj,"节点唯一id不能为空");

                    saveNodeEndEventContent(flowId, processInstanceId, activityId, activityName, tenantId,
                            variables, Convert.toStr(nodeUniqueIdObj), mainNodeId, Convert.toStr(mainNodeUniqueIdObj));

                }
            }
        }


        if (entity instanceof TaskEntityImpl) {

            TaskService taskService = SpringUtil.getBean(TaskService.class);

            //任务完成
            FlowableEntityEvent flowableEntityEvent = (FlowableEntityEvent) event;
            TaskEntityImpl task = (TaskEntityImpl) flowableEntityEvent.getEntity();
            String assignee = task.getAssignee();

            String tenantId = task.getTenantId();
            Map<String, Object> variables = taskService.getVariables(task.getId());

            String processTenantId = MapUtil.getStr(variables, FlyFlowConstant.VariableKey.PROCESS_TENANT_ID, tenantId);

            //nodeid
            String activityId = task.getTaskDefinitionKey();

            //实例id
            String processInstanceId = task.getProcessInstanceId();

            String processDefinitionId = task.getProcessDefinitionId();
            //流程id
            String flowId = FlowableUtils.getFlowId(processDefinitionId, null);
            ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto = new ProcessInstanceAssignUserRecordParamDto();
            processInstanceAssignUserRecordParamDto.setFlowId(flowId);
            processInstanceAssignUserRecordParamDto.setProcessInstanceId(processInstanceId);
            processInstanceAssignUserRecordParamDto.setData(JsonUtil.toJSONString(taskService.getVariables(task.getId())));
            processInstanceAssignUserRecordParamDto.setLocalData(JsonUtil.toJSONString(taskService.getVariablesLocal(task.getId())));
            processInstanceAssignUserRecordParamDto.setNodeId(activityId);
            processInstanceAssignUserRecordParamDto.setUserId((assignee));
            processInstanceAssignUserRecordParamDto.setTaskId(task.getId());
            processInstanceAssignUserRecordParamDto.setNodeName(task.getName());
            String taskType = task.getVariableLocal(FlyFlowConstant.VariableKey.TASK_TYPE, String.class);
            processInstanceAssignUserRecordParamDto.setTaskType(taskType);


            processInstanceAssignUserRecordParamDto.setTenantId(tenantId);
            processInstanceAssignUserRecordParamDto.setProcessTenantId(processTenantId);

            BizHttpUtil.taskEndEvent(processInstanceAssignUserRecordParamDto, tenantId);

            log.info("实体删除了：{}", JsonUtil.toJSONString(processInstanceAssignUserRecordParamDto));

        }

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.ENTITY_DELETED.toString());

    }
}

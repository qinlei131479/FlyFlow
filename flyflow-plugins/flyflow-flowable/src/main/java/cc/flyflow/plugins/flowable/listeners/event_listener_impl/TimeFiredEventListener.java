package cc.flyflow.plugins.flowable.listeners.event_listener_impl;

import cc.flyflow.plugins.flowable.listeners.EventListenerStrategy;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.ApproveNode;
import cc.flyflow.inner.api.dto.node.CrossTenantApproveNode;
import cc.flyflow.inner.api.dto.node.GroupApproveNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.ExpireSetting;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.MessageTypeEnum;
import cc.flyflow.outer.api.constants.NodeExpireSettingTypeEnum;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.delegate.event.impl.FlowableEntityEventImpl;
import org.flowable.job.service.impl.persistence.entity.JobEntityImpl;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 定时器执行了--暂时只有用户任务过期
 *
 * @author: xiaoge
 * @description
 * @date 2024-01-03 16:26
 */
@Slf4j
@Component
public class TimeFiredEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {

        log.info("任务超时了。。。");

        org.flowable.engine.delegate.event.impl.FlowableEntityEventImpl e = (FlowableEntityEventImpl) event;
        Object entity = e.getEntity();
        JobEntityImpl jobEntity = (JobEntityImpl) entity;

        String processInstanceId = e.getProcessInstanceId();
        String processDefinitionId = e.getProcessDefinitionId();
        String processTenantId = jobEntity.getTenantId();
        //流程id
        String flowId = FlowableUtils.getFlowId(processDefinitionId, processTenantId);


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);


        //获取对应的节点id  非定时器的

        //定时器的节点id
        String jobHandlerConfiguration = jobEntity.getJobHandlerConfiguration();
        Map<Object, Object> jsonObject = JsonUtil.parseObject(jobHandlerConfiguration);
        String activityId = MapUtil.getStr(jsonObject, "activityId");

        FlowElement flowNode = FlowableUtils.getFlowNode(processInstanceId, activityId);


        //主业务节点id

        String mainNodeId = FlowableUtils.getNodeIdFromExtension(flowNode);

        String taskTenantId = processTenantId;

        TaskService taskService = SpringUtil.getBean(TaskService.class);


        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, processTenantId);
        if (node != null) {
            if (node.getType().intValue() == NodeTypeEnum.APPROVAL.getValue()
                    || node.getType().intValue() == NodeTypeEnum.CROSS_TENANT_APPROVAL.getValue()
                    || node.getType().intValue() == NodeTypeEnum.GROUP_APPROVAL.getValue()
            ) {

                if (node.getType().intValue() == NodeTypeEnum.CROSS_TENANT_APPROVAL.getValue()) {
                    CrossTenantApproveNode crossTenantApproveNode = (CrossTenantApproveNode) node;
                    taskTenantId = crossTenantApproveNode.getTargetTenantId();
                }

                //分组审批时 有多个任务节点 查询任务时  要具体到某个任务节点的id
                String taskNodeId =  FlowableUtils.getValueFromExtension(flowNode, FlyFlowConstant.VariableKey.GROUP_APPROVAL_CHILD_NODE_ID, mainNodeId);;


                //查询所有进行中的用户任务
                List<Task> taskList = taskService.createTaskQuery()
                        .taskDefinitionKey(taskNodeId)
                        .taskTenantId(taskTenantId)
                        .active()
                        .processInstanceId(processInstanceId)
                        .list();

                //审批节点
                ExpireSetting expireSetting = null;
                if (node instanceof ApproveNode approveNode) {
                    expireSetting = approveNode.getExpireSetting();
                } else if (node instanceof GroupApproveNode approveNode) {
                    expireSetting = approveNode.getExpireSetting();
                }

                if (expireSetting != null && expireSetting.getEnable()) {
                    //启用了
                    if (expireSetting.getType() == NodeExpireSettingTypeEnum.PASS.getValue().intValue()) {
                        //自动通过
                        for (Task task : taskList) {
                            runtimeService.setVariableLocal(task.getExecutionId(),
                                    FlyFlowConstant.VariableKey.APPROVE_RESULT, true);
                            runtimeService.setVariableLocal(task.getExecutionId(),
                                    FlyFlowConstant.VariableKey.AUTO_COMPLETE_TASK, true);
                            taskService.complete(task.getId());
                        }

                    }
                    if (expireSetting.getType() == NodeExpireSettingTypeEnum.REFUSE.getValue().intValue()) {
                        //自动拒绝
                        for (Task task : taskList) {
                            runtimeService.setVariableLocal(task.getExecutionId(),
                                    FlyFlowConstant.VariableKey.APPROVE_RESULT, false);
                            runtimeService.setVariableLocal(task.getExecutionId(),
                                    FlyFlowConstant.VariableKey.AUTO_COMPLETE_TASK, true);
                            taskService.complete(task.getId());
                        }

                    }
                    if (expireSetting.getType() == NodeExpireSettingTypeEnum.NOTIFY.getValue().intValue()) {
                        //发送消息
                        for (Task task : taskList) {
                            Map<String, Object> processVariables = runtimeService.getVariables(task.getExecutionId());

                            //发起人


                            MessageDto messageDto = MessageDto.builder()
                                    .userId(task.getAssignee())
                                    .flowId(flowId)
                                    .processInstanceId(processInstanceId)


                                    .bizUniqueId(task.getId())
                                    .tenantId(taskTenantId)
                                    .processTenantId(processTenantId)
                                    .param(JsonUtil.toJSONString(processVariables))

                                    .type(MessageTypeEnum.EXPIRED_TASK.getValue())
                                    .readed(false).build();

                            BizHttpUtil.sendMessage(messageDto, taskTenantId);
                        }


                    }

                }
            }
        }

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.TIMER_FIRED.toString());

    }
}

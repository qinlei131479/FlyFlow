package cc.flyflow.core.listeners.event_listener_impl;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.core.listeners.EventListenerStrategy;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.event.impl.FlowableMultiInstanceActivityEventImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.NODE_JUMP_KEY;

/**
 * 多实例节点开始了
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class MultiInstanceActivityStartedEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {


        org.flowable.engine.delegate.event.impl.FlowableMultiInstanceActivityEventImpl flowableActivityEvent = (FlowableMultiInstanceActivityEventImpl) event;
        DelegateExecution execution = flowableActivityEvent.getExecution();
        String tenantId = execution.getTenantId();
        String activityId = flowableActivityEvent.getActivityId();
        String activityName = flowableActivityEvent.getActivityName();

        String processInstanceId = flowableActivityEvent.getProcessInstanceId();

        String processDefinitionId = flowableActivityEvent.getProcessDefinitionId();
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);


        //查询实际的节点id
        FlowElement flowNode = FlowableUtils.getFlowNode(processInstanceId, activityId);
        String currentNodeId = FlowableUtils.getNodeIdFromExtension(flowNode);
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, currentNodeId, tenantId);
        if (node != null) {
            //每个节点设置本地变量的节点类型
            execution.setVariableLocal(FlyFlowConstant.VariableKey.NODE_TYPE, node.getType());
        }
        String parentNodeId = MapUtil.getStr(execution.getVariables(), StrUtil.format(NODE_JUMP_KEY, activityId));
        if(StrUtil.isNotBlank(parentNodeId)){
            execution.setVariableLocal( StrUtil.format(NODE_JUMP_KEY, activityId), parentNodeId);
        }


        saveNodeStartEventContent(flowId, processInstanceId, activityId, activityName,
                flowableActivityEvent.getExecutionId(), tenantId, execution.getParentId(), node == null ? null : node.getType());

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.MULTI_INSTANCE_ACTIVITY_STARTED.toString());

    }
}

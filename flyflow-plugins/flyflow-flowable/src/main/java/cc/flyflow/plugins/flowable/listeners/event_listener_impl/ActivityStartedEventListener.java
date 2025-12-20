package cc.flyflow.plugins.flowable.listeners.event_listener_impl;

import cc.flyflow.plugins.flowable.listeners.EventListenerStrategy;
import cc.flyflow.plugins.flowable.listeners.SaveNodeStartEventParam;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.StartEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.event.impl.FlowableActivityEventImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID;

/**
 * 实例节点开始了
 *
 * @author: xiaoge
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class ActivityStartedEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {

        //节点开始执行
        FlowableActivityEventImpl flowableActivityEvent = (FlowableActivityEventImpl) event;
        DelegateExecution execution = flowableActivityEvent.getExecution();

        DelegateExecution executionParent = execution.getParent();

        String executionId = flowableActivityEvent.getExecutionId();

        String activityId = flowableActivityEvent.getActivityId();
        String activityName = flowableActivityEvent.getActivityName();
        String tenantId = execution.getTenantId();

        log.info("节点开始  节点id：{} 名字:{} executionId:{}", activityId, activityName, executionId);


        String processInstanceId = flowableActivityEvent.getProcessInstanceId();

        String processDefinitionId = flowableActivityEvent.getProcessDefinitionId();
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        //查询实际的节点id
        FlowElement flowNode = FlowableUtils.getFlowNode(processInstanceId, activityId);
        String currentNodeId = FlowableUtils.getNodeIdFromExtension(flowNode);
        Node oriNode = ParamDataStoreFactory.getInstance().getNode(flowId, currentNodeId, tenantId);
        if (oriNode != null) {
            //每个节点设置本地变量的节点类型
            execution.setVariableLocal(FlyFlowConstant.VariableKey.NODE_TYPE, oriNode.getType());


        }


        if (!(executionParent != null && executionParent.isMultiInstanceRoot())) {
            //设置节点唯一id
            String nodeUniqueId = IdUtil.fastSimpleUUID();
            execution.setVariableLocal(FlyFlowConstant.VariableKey.NODE_UNIQUE_ID, nodeUniqueId);

            //是否是flyflow的开始节点
            String mainNodeUniqueId = null;
            String isStartNode = FlowableUtils.getValueFromExtension(flowNode, FlyFlowConstant.VariableKey.IS_NODE_START_KEY, null);


            //判断是否是root节点
            if (flowNode instanceof StartEvent) {
                //说明主流程或者子流程执行了 那就生成唯一id
                mainNodeUniqueId = IdUtil.fastSimpleUUID();
                //存储
                execution.setVariable(StrUtil.format("{}_{}", MAIN_NODE_UNIQUE_ID, currentNodeId), mainNodeUniqueId);
                //存储临时变量  告知已经设置了节点唯一id了
                execution.setTransientVariable("setRootMainNodeUniqueId", true);
            } else if (StrUtil.equals(activityId, FlyFlowConstant.VariableKey.START_NODE)) {
                Object setRootMainNodeUniqueId = execution.getTransientVariable("setRootMainNodeUniqueId");
                if (setRootMainNodeUniqueId == null) {
                    mainNodeUniqueId = IdUtil.fastSimpleUUID();
                    //存储
                    execution.setVariable(StrUtil.format("{}_{}", MAIN_NODE_UNIQUE_ID, currentNodeId), mainNodeUniqueId);
                } else {
                    execution.removeTransientVariable("setRootMainNodeUniqueId");
                    mainNodeUniqueId = Convert.toStr(execution.getVariable(StrUtil.format("{}_{}", MAIN_NODE_UNIQUE_ID, currentNodeId)));
                }

            } else if (Convert.toBool(isStartNode, false)) {
                mainNodeUniqueId = IdUtil.fastSimpleUUID();
                //存储
                execution.setVariable(StrUtil.format("{}_{}", MAIN_NODE_UNIQUE_ID, currentNodeId), mainNodeUniqueId);
            } else {
                //要去获取主节点的唯一id
                mainNodeUniqueId = Convert.toStr(execution.getVariable(StrUtil.format("{}_{}", MAIN_NODE_UNIQUE_ID, currentNodeId)));
            }
            execution.setVariableLocal(MAIN_NODE_UNIQUE_ID, mainNodeUniqueId);

            saveNodeStartEventContent(
                    new SaveNodeStartEventParam(flowId, processInstanceId, activityId, activityName, execution.getId(), tenantId, execution.getParentId(), oriNode == null ? null : oriNode.getType(), false, currentNodeId, nodeUniqueId, mainNodeUniqueId));
        }


    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.ACTIVITY_STARTED.toString());

    }
}

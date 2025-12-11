package cc.flyflow.plugins.flowable.listeners.event_listener_impl;

import cc.flyflow.plugins.flowable.listeners.EventListenerStrategy;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.event.impl.FlowableActivityEventImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 实例节点结束了
 *
 * @author: xiaoge
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class ActivityCompletedEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        //节点完成执行

        FlowableActivityEventImpl flowableActivityEvent = (FlowableActivityEventImpl) event;
        DelegateExecution execution = flowableActivityEvent.getExecution();


        String activityId = flowableActivityEvent.getActivityId();
        String activityName = flowableActivityEvent.getActivityName();
        String activityType = flowableActivityEvent.getActivityType();
        log.info("普通节点完成 节点id：{} 名字:{} 节点类型：{}", activityId, activityName, activityType);
        String executionId = flowableActivityEvent.getExecutionId();
        Map<String, Object> variables = runtimeService.getVariables(executionId);

        String processInstanceId = flowableActivityEvent.getProcessInstanceId();

        String processDefinitionId = flowableActivityEvent.getProcessDefinitionId();
        String tenantId = execution.getTenantId();
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        String mainNodeId = FlowableUtils.getNodeIdFromExtension(processInstanceId, activityId);


        DelegateExecution parent = execution.getParent();
        if (parent != null && parent.isMultiInstanceRoot()) {
            //上级是多实例
        } else {
            //节点唯一id
            Object nodeUniqueIdObj = execution.getVariableLocal(FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);
            Object mainNodeUniqueIdObj = execution.getVariableLocal(FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);
            //定时器

            if (CharSequenceUtil.equals("boundaryEvent", activityType) && StrUtil.isBlankIfStr(nodeUniqueIdObj)) {
                return;
            }


            Assert.notNull(nodeUniqueIdObj, "节点唯一id不能为空");

            saveNodeEndEventContent(flowId, processInstanceId, activityId, activityName, tenantId,
                    variables, Convert.toStr(nodeUniqueIdObj), mainNodeId, Convert.toStr(mainNodeUniqueIdObj));


        }


    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.ACTIVITY_COMPLETED.toString());

    }
}

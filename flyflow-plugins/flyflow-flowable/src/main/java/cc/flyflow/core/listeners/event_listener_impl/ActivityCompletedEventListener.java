package cc.flyflow.core.listeners.event_listener_impl;

import cc.flyflow.core.listeners.EventListenerStrategy;
import cc.flyflow.core.utils.FlowableUtils;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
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
 * @author Huijun Zhao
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

        //节点唯一id
        Object nodeUniqueIdObj = execution.getVariableLocal(FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);

        Assert.isFalse(StrUtil.isBlankIfStr(nodeUniqueIdObj));

        String activityId = flowableActivityEvent.getActivityId();
        String activityName = flowableActivityEvent.getActivityName();
        log.info("普通节点完成 节点id：{} 名字:{}", activityId, activityName);
        String executionId = flowableActivityEvent.getExecutionId();
        Map<String, Object> variables = runtimeService.getVariables(executionId);

        String processInstanceId = flowableActivityEvent.getProcessInstanceId();

        String processDefinitionId = flowableActivityEvent.getProcessDefinitionId();
        String tenantId = execution.getTenantId();
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        DelegateExecution parent = execution.getParent();
        if (parent != null && parent.isMultiInstanceRoot()) {
            //上级是多实例
        } else {

            saveNodeEndEventContent(flowId, processInstanceId, activityId, activityName, executionId, tenantId,
                    variables, Convert.toStr(nodeUniqueIdObj));


        }


    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.ACTIVITY_COMPLETED.toString());

    }
}

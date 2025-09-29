package cc.flyflow.core.listeners.event_listener_impl;

import cc.flyflow.core.listeners.EventListenerStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * 实体挂起
 */
@Slf4j
@Component
public class EntitySuspendedEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {

        org.flowable.engine.delegate.event.impl.FlowableEntityEventImpl flowableEntityEvent = (org.flowable.engine.delegate.event.impl.FlowableEntityEventImpl) event;
        Object entity = flowableEntityEvent.getEntity();
        if (entity instanceof ExecutionEntityImpl) {
            ExecutionEntityImpl executionEntity = (ExecutionEntityImpl) entity;
            String processInstanceId = executionEntity.getProcessInstanceId();
            String activityId = executionEntity.getActivityId();
            if (StrUtil.isBlank(activityId)) {
                BizHttpUtil.suspendProcessInstanceId(processInstanceId, executionEntity.getTenantId());
            }

        }

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.ENTITY_SUSPENDED.toString());

    }
}

package cc.flyflow.core.listeners.event_listener_impl;

import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.extra.spring.SpringUtil;
import cc.flyflow.common.dto.ProcessInstanceVariableDto;
import cc.flyflow.core.listeners.EventListenerStrategy;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.variable.service.event.impl.FlowableVariableEventImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * 变量修改了
 */
@Slf4j
@Component
public class VariableUpdatedEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {
        log.info("变量修改了：{}",event.getClass().getCanonicalName());
        org.flowable.variable.service.event.impl.FlowableVariableEventImpl flowableVariableEvent= (FlowableVariableEventImpl) event;
        String variableName = flowableVariableEvent.getVariableName();
        Object variableValue = flowableVariableEvent.getVariableValue();
        String processInstanceId = flowableVariableEvent.getProcessInstanceId();
        log.info("变量：{} {}",variableName,variableValue);

        String processDefinitionId = flowableVariableEvent.getProcessDefinitionId();


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).singleResult();
        String tenantId = processInstance.getTenantId();


        ProcessInstanceVariableDto processInstanceVariableDto = new ProcessInstanceVariableDto();
        processInstanceVariableDto.setProcessInstanceId(processInstanceId);
        processInstanceVariableDto.setTenantId(tenantId);
        processInstanceVariableDto.setVariableName(variableName);
        processInstanceVariableDto.setVariableValue(variableValue);

        BizHttpUtil.variableUpdatedEvent(processInstanceVariableDto,tenantId );

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.VARIABLE_UPDATED.toString());

    }
}

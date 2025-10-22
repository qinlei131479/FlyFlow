package cc.flyflow.flowable.listeners.event_listener_impl;

import cc.flyflow.flowable.listeners.EventListenerStrategy;
import cc.flyflow.flowable.utils.BizHttpUtil;
import cc.flyflow.outer.api.dto.ProcessInstanceVariableDto;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.extra.spring.SpringUtil;
import jakarta.annotation.PostConstruct;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.variable.service.event.impl.FlowableVariableEventImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.concurrent.ArrayBlockingQueue;

/**
 * 变量修改了
 * <p>
 * 可以改成异步使用 但是要按照流程实例id依次排队消费
 */
@Slf4j
@Component
public class VariableUpdatedEventListener implements EventListenerStrategy, InitializingBean {

    //存放队列的
    //TODO  建议存入mq异步消费  并且根据流程实例id进行分组顺序消费
    private static final ArrayBlockingQueue<ProcessInstanceVariableDto> ARRAY_BLOCKING_QUEUE =
            new ArrayBlockingQueue<>(10000);

    @PostConstruct
    public void init() {
        ThreadUtil.execute(() -> {
            try {
                while (true) {
                    ProcessInstanceVariableDto take = ARRAY_BLOCKING_QUEUE.take();

                    BizHttpUtil.variableUpdatedEvent(take, take.getTenantId());
                }
            } catch (Exception e) {
                log.error("线程里消费变量变化队列数据失败：", e);
            }
        });
    }

    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @SneakyThrows
    @Override
    public void handle(FlowableEvent event) {
        log.info("变量修改了：{}", event.getClass().getCanonicalName());
        org.flowable.variable.service.event.impl.FlowableVariableEventImpl flowableVariableEvent = (FlowableVariableEventImpl) event;
        String variableName = flowableVariableEvent.getVariableName();
        Object variableValue = flowableVariableEvent.getVariableValue();
        String processInstanceId = flowableVariableEvent.getProcessInstanceId();
        log.info("变量：{} {}", variableName, variableValue);


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).singleResult();
        String tenantId = processInstance.getTenantId();


        ProcessInstanceVariableDto processInstanceVariableDto = new ProcessInstanceVariableDto();
        processInstanceVariableDto.setProcessInstanceId(processInstanceId);
        processInstanceVariableDto.setTenantId(tenantId);
        processInstanceVariableDto.setVariableName(variableName);
        processInstanceVariableDto.setVariableValue(variableValue);

        ARRAY_BLOCKING_QUEUE.put(processInstanceVariableDto);


    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.VARIABLE_UPDATED.toString());

    }
}

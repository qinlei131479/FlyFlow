package cc.flyflow.plugins.flowable.listeners.event_listener_impl;

import cc.flyflow.plugins.flowable.listeners.EventListenerStrategy;
import cc.flyflow.inner.api.api.mq.MqProducerApi;
import cc.flyflow.inner.api.dto.mq.SendDto;
import cc.flyflow.outer.api.dto.ProcessInstanceVariableDto;
import cn.hutool.extra.spring.SpringUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.variable.service.event.impl.FlowableVariableEventImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 变量修改了
 * <p>
 * 可以改成异步使用 但是要按照流程实例id依次排队消费
 * @author: xiaoge
 */
@Slf4j
@Component
public class VariableUpdatedEventListener implements EventListenerStrategy, InitializingBean {


    @Autowired(required = false)
    private MqProducerApi mqProducerApi;


    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @SneakyThrows
    @Override
    public void handle(FlowableEvent event) {

        org.flowable.variable.service.event.impl.FlowableVariableEventImpl flowableVariableEvent = (FlowableVariableEventImpl) event;
        String variableName = flowableVariableEvent.getVariableName();
        Object variableValue = flowableVariableEvent.getVariableValue();
        String processInstanceId = flowableVariableEvent.getProcessInstanceId();
        String taskId = flowableVariableEvent.getTaskId();
        String processDefinitionId = flowableVariableEvent.getProcessDefinitionId();



        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).singleResult();
        String tenantId = processInstance.getTenantId();
        String flowId = processInstance.getProcessDefinitionKey();


        ProcessInstanceVariableDto processInstanceVariableDto = new ProcessInstanceVariableDto();
        processInstanceVariableDto.setProcessInstanceId(processInstanceId);
        processInstanceVariableDto.setTenantId(tenantId);
        processInstanceVariableDto.setTaskId(taskId);
        processInstanceVariableDto.setFlowId(flowId);
        processInstanceVariableDto.setTime(System.currentTimeMillis());
        processInstanceVariableDto.setVariableName(variableName);
        processInstanceVariableDto.setVariableValue(variableValue);

        if (mqProducerApi != null) {
            if (TransactionSynchronizationManager.isActualTransactionActive()) {
                // 注册事务同步
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_COMMITTED) {
                            log.info("事务已提交");
                            SendDto<Object> sendDto = new SendDto<>();
                            sendDto.setData(processInstanceVariableDto);
                            sendDto.setDelayLevel(3);
                            sendDto.setTopic(MqProducerApi.FLOW_VARIABLE_TOPIC);
                            mqProducerApi.send(sendDto);
                        }
                    }
                });
            }else{

                SendDto<Object> sendDto = new SendDto<>();
                sendDto.setData(processInstanceVariableDto);
                sendDto.setDelayLevel(3);
                sendDto.setTopic(MqProducerApi.FLOW_VARIABLE_TOPIC);

                mqProducerApi.send(sendDto);

            }
        }




    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.VARIABLE_UPDATED.toString());
        afterPropertiesSet(FlowableEngineEventType.VARIABLE_CREATED.toString());

    }
}

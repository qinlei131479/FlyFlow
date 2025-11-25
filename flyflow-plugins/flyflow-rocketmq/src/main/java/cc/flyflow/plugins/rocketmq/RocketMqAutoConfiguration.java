package cc.flyflow.plugins.rocketmq;


import cc.flyflow.inner.api.api.mq.MqListenerApi;
import cc.flyflow.inner.api.api.mq.MqProducerApi;
import cc.flyflow.plugins.rocketmq.consumer.EmailMessageConsumerService;
import cc.flyflow.plugins.rocketmq.consumer.FlowableVariableConsumerService;
import cc.flyflow.plugins.rocketmq.consumer.MessageConsumerService;
import cc.flyflow.plugins.rocketmq.consumer.ThirdMessageConsumerService;
import cc.flyflow.plugins.rocketmq.producer.ProducerServiceImpl;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/6/15 10:54
 */
@Configuration("flyflowRocketMqAutoConfiguration")
public class RocketMqAutoConfiguration {

    @Bean("flyflowRocketMqProducer")
    public MqProducerApi createProducerService(RocketMQTemplate rocketMQTemplate) {
        ProducerServiceImpl event = new ProducerServiceImpl();
        event.setRocketMQTemplate(rocketMQTemplate);
        return event;
    }
    @Bean("flyflowRocketMqEmailMessageConsumerService")
    public EmailMessageConsumerService createEmailMessageConsumerService(@Autowired(required = false) MqListenerApi mqListenerApi) {
        EmailMessageConsumerService event = new EmailMessageConsumerService();
        event.setMqListenerApi(mqListenerApi);
        return event;
    }

    @Bean("flyflowRocketMqFlowableVariableConsumerService")
    public FlowableVariableConsumerService createFlowableVariableConsumerService(@Autowired(required = false) MqListenerApi mqListenerApi) {
        FlowableVariableConsumerService event = new FlowableVariableConsumerService();
        event.setMqListenerApi(mqListenerApi);
        return event;
    }

    @Bean("flyflowRocketMqMessageConsumerService")
    public MessageConsumerService createMessageConsumerService(@Autowired(required = false) MqListenerApi mqListenerApi) {
        MessageConsumerService event = new MessageConsumerService();
        event.setMqListenerApi(mqListenerApi);
        return event;
    }
    @Bean("flyflowRocketMqThirdMessageConsumerService")
    public ThirdMessageConsumerService createThirdMessageConsumerService(@Autowired(required = false) MqListenerApi mqListenerApi) {
        ThirdMessageConsumerService event = new ThirdMessageConsumerService();
        event.setMqListenerApi(mqListenerApi);
        return event;
    }


}

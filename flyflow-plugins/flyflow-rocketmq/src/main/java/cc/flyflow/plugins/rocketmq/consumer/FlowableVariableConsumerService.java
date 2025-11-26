package cc.flyflow.plugins.rocketmq.consumer;

import cc.flyflow.inner.api.api.mq.MqListenerApi;
import cc.flyflow.inner.api.api.mq.MqProducerApi;
import cc.flyflow.outer.api.dto.ProcessInstanceVariableDto;
import cn.hutool.core.lang.Assert;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;

/**
 * @className: MessageConsumerService
 * @author: xiaoge
 * @date: 2025/11/20 19:34
 * @Version: 1.0
 * @description:
 */
@RocketMQMessageListener(consumerGroup = "flyflow-flowable-variable", topic = MqProducerApi.FLOW_VARIABLE_TOPIC)
@Slf4j
@Setter
public class FlowableVariableConsumerService implements RocketMQListener<ProcessInstanceVariableDto> {

    private MqListenerApi mqListenerApi;

    @Override
    public void onMessage(ProcessInstanceVariableDto message) {
        log.info("收到工作流变量推送消息：{} ", message);

        if (mqListenerApi != null) {
            Assert.isTrue(mqListenerApi.consume(MqProducerApi.FLOW_VARIABLE_TOPIC, message));
        }
    }
}
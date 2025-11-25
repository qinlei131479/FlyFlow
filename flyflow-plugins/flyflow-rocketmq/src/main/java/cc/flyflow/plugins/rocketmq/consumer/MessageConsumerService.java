package cc.flyflow.plugins.rocketmq.consumer;

import cc.flyflow.inner.api.api.mq.MqListenerApi;
import cc.flyflow.inner.api.api.mq.MqProducerApi;
import cc.flyflow.outer.api.dto.third.MessageDto;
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
@RocketMQMessageListener(consumerGroup = "flyflow-message", topic = MqProducerApi.MESSAGE_TOPIC)
@Slf4j
@Setter
public class MessageConsumerService implements RocketMQListener<MessageDto> {

    private MqListenerApi mqListenerApi;

    @Override
    public void onMessage(MessageDto message) {
        log.info("收到消息：{} ", message);

        if (mqListenerApi != null) {
            Assert.isTrue(mqListenerApi.consume(MqProducerApi.MESSAGE_TOPIC, message));
        }
    }
}
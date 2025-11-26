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
 * @className: ThirdMessageConsumerService
 * @author: xiaoge
 * @date: 2025/11/20 19:34
 * @Version: 1.0
 * @description:
 */
@Setter
@RocketMQMessageListener(consumerGroup = "flyflow-third-message", topic = MqProducerApi.THIRD_MESSAGE_TOPIC)
@Slf4j
public class ThirdMessageConsumerService implements RocketMQListener<MessageDto> {

    private MqListenerApi mqListenerApi;

    @Override
    public void onMessage(MessageDto message) {
        log.info("收到第三方消息：{} ", message);

        if (mqListenerApi != null) {
            Assert.isTrue(mqListenerApi.consume(MqProducerApi.THIRD_MESSAGE_TOPIC, message));
        }
    }
}
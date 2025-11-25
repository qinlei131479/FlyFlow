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
 * @className: EmailMessageConsumerService
 * @author: xiaoge
 * @date: 2025/11/20 19:34
 * @Version: 1.0
 * @description:
 */
@RocketMQMessageListener(consumerGroup = "flyflow-email-message", topic = MqProducerApi.EMAIL_MESSAGE_TOPIC)
@Slf4j
@Setter
public class EmailMessageConsumerService implements RocketMQListener<MessageDto> {

    private MqListenerApi mqListenerApi;

    @Override
    public void onMessage(MessageDto message) {
        log.info("收到邮件消息：{} ", message);

        if (mqListenerApi != null) {
            Assert.isTrue(mqListenerApi.consume(MqProducerApi.EMAIL_MESSAGE_TOPIC, message));
        }
    }
}
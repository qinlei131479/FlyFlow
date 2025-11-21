package cc.flyflow.plugins.rocketmq.producer;

import cc.flyflow.inner.api.api.mq.MqProducerApi;
import cc.flyflow.inner.api.dto.mq.SendDto;
import lombok.Setter;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;

/**
 * @className: ProducerServiceImpl
 * @author: xiaoge
 * @date: 2025/11/20 17:25
 * @Version: 1.0
 * @description:
 */
@Setter
public class ProducerServiceImpl implements MqProducerApi {

    private RocketMQTemplate rocketMQTemplate;

    /**
     * 随机发送  即无序的
     *
     * @param sendDto
     */
    @Override
    public <T> void send(SendDto<T> sendDto) {
        if (sendDto.getDelayLevel() == null) {
            rocketMQTemplate.syncSend(sendDto.getTopic(), sendDto.getData());
            return;
        }
        rocketMQTemplate.syncSend(sendDto.getTopic(),
                MessageBuilder.withPayload(sendDto.getData()).build(),
                30000, // 超时时间
                sendDto.getDelayLevel() // 延迟级别，例如3表示10秒
        );
    }


}

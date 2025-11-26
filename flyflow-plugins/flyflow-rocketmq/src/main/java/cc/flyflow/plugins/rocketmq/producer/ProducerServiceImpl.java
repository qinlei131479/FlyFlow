package cc.flyflow.plugins.rocketmq.producer;

import cc.flyflow.inner.api.api.mq.MqProducerApi;
import cc.flyflow.inner.api.dto.mq.SendDto;
import lombok.Setter;
import org.apache.rocketmq.spring.core.RocketMQTemplate;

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

        rocketMQTemplate.syncSend(sendDto.getTopic(), sendDto.getData());


    }


}

package cc.flyflow.plugins.mq.producer;

import cc.flyflow.inner.api.api.mq.MqProducerApi;
import cc.flyflow.inner.api.dto.mq.SendDto;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.Setter;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * @className: ProducerServiceImpl
 * @author: xiaoge
 * @date: 2025/11/20 17:25
 * @Version: 1.0
 * @description:
 */
@Setter
public class ProducerServiceImpl implements MqProducerApi {


    /**
     * 随机发送  即无序的
     *
     * @param sendDto
     */
    @Override
    public <T> void send(SendDto<T> sendDto) {
        RedisTemplate redisTemplate = SpringUtil.getBean(RedisTemplate.class);
        sendDto.setMessageId(IdUtil.fastSimpleUUID());
        redisTemplate.convertAndSend(sendDto.getTopic(),sendDto);

    }


}

package cc.flyflow.plugins.mq.producer;

import cc.flyflow.inner.api.api.mq.MqProducerApi;
import cc.flyflow.inner.api.dto.mq.SendDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.plugins.mq.convert.MqSendDtoConvert;
import cc.flyflow.plugins.mq.dto.MqSendDto;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * @className: ProducerServiceImpl
 * @author: xiaoge
 * @date: 2025/11/20 17:25
 * @Version: 1.0
 * @description:
 */
@Slf4j
@Setter
public class ProducerServiceImpl implements MqProducerApi {


    /**
     * 随机发送  即无序的
     *
     * @param sendDto
     */
    @Override
    public <T> void send(SendDto<T> sendDto) {

        MqSendDto mqSendDto = MqSendDtoConvert.IINSTANCE.sendDtoToMqSendDto(sendDto);
        RedisTemplate redisTemplate = SpringUtil.getBean(RedisTemplate.class);
        mqSendDto.setMessageId(IdUtil.fastSimpleUUID());
        log.info("发送mq消息：{}", JsonUtil.toJSONString(mqSendDto));

        redisTemplate.convertAndSend(mqSendDto.getTopic(),mqSendDto);

    }


}

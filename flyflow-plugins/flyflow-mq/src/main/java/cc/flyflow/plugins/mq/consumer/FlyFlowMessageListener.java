package cc.flyflow.plugins.mq.consumer;

import cc.flyflow.inner.api.api.mq.MqListenerApi;
import cc.flyflow.plugins.mq.dto.MqSendDto;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;

/**
 * @className: FlyFlowMessageListener
 * @author: xiaoge
 * @date: 2025/11/21 17:38
 * @Version: 1.0
 * @description:
 */
@Setter
@Slf4j
public class FlyFlowMessageListener implements MessageListener {
    private MqListenerApi mqListenerApi;


    private static String REDIS_KEY_MQ_UNIQUE_ID = "FlyFLow:MQ:UniqueId:{}";


    /**
     * Callback for processing received objects through Redis.
     *
     * @param message message must not be {@literal null}.
     * @param pattern pattern matching the channel (if specified) - can be {@literal null}.
     */
    @Override
    public void onMessage(Message message, byte[] pattern) {
        RedisTemplate redisTemplate = SpringUtil.getBean(RedisTemplate.class);
        //序列化对象（特别注意：发布的时候需要设置序列化；订阅方也需要设置序列化）
        byte[] body = message.getBody();
        MqSendDto deserialize = (MqSendDto)redisTemplate.getValueSerializer().deserialize(body);

        String messageId = deserialize.getMessageId();

        Boolean b = redisTemplate.opsForValue().setIfAbsent(StrUtil.format(REDIS_KEY_MQ_UNIQUE_ID,messageId), messageId, Duration.ofHours(2));
      log.info("消息id：{} 是否存在：{}",messageId,b);
        if(!b){
            return;
        }

        // 接收的topic
        String topic = new String(pattern);
        log.info("topic:{},data:{}", topic, deserialize);
        if (mqListenerApi != null) {
            mqListenerApi.consume(topic,deserialize.getData());
        }
    }

}
package cc.flyflow.plugins.mq;

import cc.flyflow.inner.api.api.mq.MqListenerApi;
import cc.flyflow.inner.api.api.mq.MqProducerApi;
import cc.flyflow.plugins.mq.consumer.*;
import cc.flyflow.plugins.mq.producer.ProducerServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;

/**
 * @className: MqAutoConfiguration
 * @author: xiaoge
 * @date: 2025/11/21 16:15
 * @Version: 1.0
 * @description:
 */
@Configuration("flyflowMqAutoConfiguration")
public class MqAutoConfiguration {


    @Bean(value = "flyflowMqProducerService")
    public ProducerServiceImpl createProducerServiceImpl( ) {
        ProducerServiceImpl producerService = new ProducerServiceImpl();

        return producerService;
    }

    @Bean("flyflowMqFlyFlowMessageListener")
    public FlyFlowMessageListener createFlyFlowMessageListener(@Autowired(required = false) MqListenerApi mqListenerApi) {
        FlyFlowMessageListener event = new FlyFlowMessageListener();
        event.setMqListenerApi(mqListenerApi);
        return event;
    }

    /**
     * Redis消息监听器容器
     * 这个容器加载了RedisConnectionFactory和消息监听器
     * 可以添加多个监听不同话题的redis监听器，只需要把消息监听器和相应的消息订阅处理器绑定，该消息监听器
     * 通过反射技术调用消息订阅处理器的相关方法进行一些业务处理
     *
     * @param redisConnectionFactory 连接工厂
     * @param adapter                适配器
     * @return redis消息监听容器
     */
    @Bean
    @SuppressWarnings("all")
    public RedisMessageListenerContainer container(RedisConnectionFactory redisConnectionFactory,
                                                   MessageListenerAdapter adapter) {


        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        // 监听所有库的key过期事件
        container.setConnectionFactory(redisConnectionFactory);
        // 所有的订阅消息，都需要在这里进行注册绑定,new PatternTopic(TOPIC_NAME1)表示发布的主题信息
        // 可以添加多个 messageListener，配置不同的通道
        container.addMessageListener(adapter, new PatternTopic(MqProducerApi.EMAIL_MESSAGE_TOPIC));
        container.addMessageListener(adapter, new PatternTopic(MqProducerApi.FLOW_VARIABLE_TOPIC));
        container.addMessageListener(adapter, new PatternTopic(MqProducerApi.MESSAGE_TOPIC));
        container.addMessageListener(adapter, new PatternTopic(MqProducerApi.THIRD_MESSAGE_TOPIC));


        /**
         * 设置序列化对象
         * 特别注意：1. 发布的时候需要设置序列化；订阅方也需要设置序列化
         *         2. 设置序列化对象必须放在[加入消息监听器]这一步后面，否则会导致接收器接收不到消息
         */
        Jackson2JsonRedisSerializer seria = new Jackson2JsonRedisSerializer(Object.class);

        container.setTopicSerializer(seria);

        return container;
    }

    /**
     * 这个地方是给messageListenerAdapter 传入一个消息接受的处理器，利用反射的方法调用“receiveMessage”
     * 也有好几个重载方法，这边默认调用处理器的方法 叫OnMessage
     *
     * @param flyFlowMessageListener
     * @return
     */
    @Bean
    public MessageListenerAdapter listenerAdapter(FlyFlowMessageListener flyFlowMessageListener) {
        MessageListenerAdapter receiveMessage = new MessageListenerAdapter(flyFlowMessageListener);

        // 创建 JSON 序列化工具
        GenericJackson2JsonRedisSerializer jsonRedisSerializer = new GenericJackson2JsonRedisSerializer();
        receiveMessage.setSerializer(jsonRedisSerializer);
        return receiveMessage;
    }
}

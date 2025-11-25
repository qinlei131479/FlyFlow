package cc.flyflow.inner.api.api.mq;

/**
 * @className: MqListenerApi
 * @author: xiaoge
 * @date: 2025/11/20 21:20
 * @Version: 1.0
 * @description:
 */
public interface MqListenerApi {
    /**
     * 消费消息
     * @param topic
     * @param object
     * @return
     */
    boolean consume(String topic,Object object);

}

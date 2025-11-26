package cc.flyflow.inner.api.api.mq;

import cc.flyflow.inner.api.dto.mq.SendDto;

/**
 * @className: SenderApi
 * @author: xiaoge
 * @date: 2025/11/20 17:18
 * @Version: 1.0
 * @description:
 */
public interface MqProducerApi {
    /**
     * 随机发送  即无序的
     * @param sendDto
     * @param <T>
     */
    <T> void send(SendDto<T> sendDto);

    String EMAIL_MESSAGE_TOPIC = "email-message-topic";
    String FLOW_VARIABLE_TOPIC = "flow-variable-topic";
    String MESSAGE_TOPIC = "message-topic";
    String THIRD_MESSAGE_TOPIC = "third-message-topic";

}

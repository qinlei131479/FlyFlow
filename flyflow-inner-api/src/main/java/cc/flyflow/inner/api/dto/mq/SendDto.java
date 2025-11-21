package cc.flyflow.inner.api.dto.mq;

import lombok.Data;

/**
 * @className: SendDto
 * @author: xiaoge
 * @date: 2025/11/20 17:20
 * @Version: 1.0
 * @description:
 */
@Data
public class SendDto<T> {

    private T data;
    /**
     * 延迟多少秒发送
     */
    private Integer delayLevel;
    /**
     * 发送主题
     */
    private String topic;
    /**
     * 消息id
     */
    private String messageId;
}

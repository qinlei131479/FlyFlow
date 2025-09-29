package cc.flyflow.biz.strategy.message;

import cc.flyflow.outer.api.dto.third.MessageDto;

/**
 * 节点策略
 */
public interface ThirdMessageStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(String key) {
        ThirdMessageStrategyFactory.register(key, this);
    }

    /**
     * 发送消息
     *
     * @param messageDto
     */
    void sendMessage(MessageDto messageDto);


}

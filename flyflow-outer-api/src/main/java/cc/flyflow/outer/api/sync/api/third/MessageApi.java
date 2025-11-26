package cc.flyflow.outer.api.sync.api.third;

import cc.flyflow.outer.api.dto.third.MessageDto;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/16 20:52
 */
public interface MessageApi {
    /**
     * 发送消息
     *
     * @param messageDto
     */
    void sendMsg(MessageDto messageDto);

}

package cc.flyflow.common.sync.api.third;

import cc.flyflow.common.dto.third.MessageDto;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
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

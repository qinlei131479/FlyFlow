package cc.flyflow.common.sync.api.third;

import cc.flyflow.common.dto.R;

import java.io.InputStream;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/17 22:39
 */
public interface NotifyApi {
    /**
     * 收到消息
     *
     * @param msgSignature
     * @param timestamp
     * @param nonce
     * @param echostr
     * @return
     */
    R receive(String msgSignature, String timestamp, String nonce,
              String echostr, InputStream inputStream);
}

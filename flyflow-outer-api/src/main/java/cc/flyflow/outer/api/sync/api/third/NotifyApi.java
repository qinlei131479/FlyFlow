package cc.flyflow.outer.api.sync.api.third;

import cc.flyflow.outer.api.dto.R;

import java.io.InputStream;

/**
 * @author xiaoge
 * @version 1.0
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
    R<Object> receive(String msgSignature, String timestamp, String nonce,
                      String echostr, InputStream inputStream);
}

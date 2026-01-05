package cc.flyflow.server.encrypt;

import cc.flyflow.inner.api.utils.EncryptUtil;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/8/7 22:14
 */
@Slf4j
public class DecodeInputMessage implements HttpInputMessage {

    private HttpHeaders headers;

    private InputStream body;

    public DecodeInputMessage(HttpInputMessage httpInputMessage) {
        // 这里是body 读取之前的处理
        this.headers = httpInputMessage.getHeaders();

        try {
            // 1、解码得到aes 密钥


            // 2、从inputStreamReader 得到aes 加密的内容
            String encodeAesContent =
                    new BufferedReader(new InputStreamReader(httpInputMessage.getBody())).lines().collect(Collectors.joining(System.lineSeparator()));
//            encodeAesContent=StrUtil.subBetween(encodeAesContent, "\"", "\"");
            R r = JsonUtil.parseObject(encodeAesContent, R.class);
            String s = EncryptUtil.decrypt(r.getData().toString());


            // 3、AES通过密钥CBC解码
            if (StrUtil.isNotBlank(s)) {
                // 4、重新写入到controller
                this.body = new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            log.error("Error",e);
        }
    }



    @Override
    public InputStream getBody() throws IOException {
        return body;
    }

    @Override
    public HttpHeaders getHeaders() {
        return headers;
    }
}

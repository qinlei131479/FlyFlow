package cc.flyflow.inner.api.utils;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Sm4的加密和解密
 *
 * @author xiaoge
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class EncryptUtil {


    /**
     * base 64 decode
     *
     * @param base64Code 待解码的base 64 code
     * @return 解码后的byte[]
     * @
     */
    public static byte[] base64Decode(String base64Code) {
        return StrUtil.isBlank(base64Code) ? null : cn.hutool.core.codec.Base64.decode(base64Code);
    }


    /**
     * AES加密
     *
     * @param content 待加密的内容
     * @return 加密后的byte[]
     * @
     */
    public static String  encryptToBytes(String content) {


        String property = SpringUtil.getProperty("request-encrypt.key");
        Assert.notBlank(property, "请配置密钥");
        byte[] bytes = HexUtil.decodeHex(property);
        SM4 sm4 = SmUtil.sm4(bytes);
        return sm4.encryptBase64(content);

    }


    /**
     * AES加密为base 64 code
     *
     * @param content 待加密的内容
     * @return 加密后的base 64 code
     * @
     */
    public static String encrypt(String content) {
        return (encryptToBytes(content));
    }

    /**
     * AES解密
     *
     * @param encryptBytes 待解密的byte[]
     * @return 解密后的String
     * @
     */
    public static String decryptByBytes(byte[] encryptBytes) {

        String property = SpringUtil.getProperty("request-encrypt.key");
        Assert.notBlank(property, "请配置密钥");

        byte[] bytes = HexUtil.decodeHex(property);
        SM4 sm4 = SmUtil.sm4(bytes);

        return sm4.decryptStr(encryptBytes, CharsetUtil.CHARSET_UTF_8);
    }


    /**
     * 将base 64 code AES解密
     *
     * @param encryptStr 待解密的base 64 code
     * @return 解密后的string
     * @
     */
    public static String decrypt(String encryptStr) {
        return StrUtil.isBlank(encryptStr) ? null : decryptByBytes(base64Decode(encryptStr));
    }


    public static void main(String[] args) {
        byte[] bytes = HexUtil.decodeHex("580bb8fb1ba48160a29e65712d727022");
        SM4 sm4 = SmUtil.sm4(bytes);
        String s = sm4.encryptBase64("{\n" +
                "    \"processInstanceId\": \"88d469d9-d505-11f0-b15c-366f243011bd\",\n" +
                "    \"a\": \"aadd水电费\",\n" +
                "    \"b\": \"[{\\\"id\\\":\\\"225179802422190080\\\",\\\"name\\\":\\\"宇文荒雪\\\",\\\"type\\\":\\\"user\\\"}]\",\n" +
                "    \"triggerNodeId\": \"flyflow_node_879378645314_receive_task\",\n" +
                "    \"nodeType\": 11,\n" +
                "    \"processUniqueId\": \"flyflow_flow_879083883258\",\n" +
                "    \"nodeUniqueId\": \"eabf3f43c30e4ee1b99a290c25d336c0\",\n" +
                "    \"flyflowHttpBizStatus\": \"init\",\n" +
                "    \"flyflowTraceId\": \"96781150548054767919104\",\n" +
                "    \"flowId\": \"pCnUodY1765288005166\",\n" +
                "    \"nodeId\": \"flyflow_node_879378645314\"\n" +
                "}");
        System.out.println(s);
    }
}

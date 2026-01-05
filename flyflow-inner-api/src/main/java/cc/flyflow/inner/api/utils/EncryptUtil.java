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
     * 字符串转字节流
     *
     * @param str 待解码的code
     * @return 解码后的byte[]
     * @
     */
    public static byte[] decodeStrToByte(String str) {
        return StrUtil.isBlank(str) ? null : HexUtil.decodeHex(str);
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
        return sm4.encryptHex(content);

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
     * 将 code AES解密
     *
     * @param encryptStr 待解密的base 64 code
     * @return 解密后的string
     * @
     */
    public static String decrypt(String encryptStr) {
        return StrUtil.isBlank(encryptStr) ? null : decryptByBytes(decodeStrToByte(encryptStr));
    }


    public static void main(String[] args) {
        byte[] bytes = HexUtil.decodeHex("580bb8fb1ba48160a29e65712d727022");
        SM4 sm4 = SmUtil.sm4(bytes);
        String s = sm4.encryptHex("打撒分公司的噶是的发烧");
        System.out.println(s);
        System.out.println(s.length());
        //d6eb6be3aef0addd3b4b31ce2747dd9959b7edb3fe84a193cba0d15f7bcb824bef00952eadcf0dc03156b69565d8f121
        //1utr467wrd07SzHOJ0fdmVm37bP+hKGTy6DRX3vLgkvvAJUurc8NwDFWtpVl2PEh
    }
}

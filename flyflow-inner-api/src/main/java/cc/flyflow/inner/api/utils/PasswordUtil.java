package cc.flyflow.inner.api.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/12/13 21:45
 */
public class PasswordUtil {

    public static String produceFinalPassword(String password, String key) {
        String s = SecureUtil.md5(password);
        String s1 = SecureUtil.sha1(key);
        return SecureUtil.md5(StrUtil.format("{}**{}",s1,s));
    }

}

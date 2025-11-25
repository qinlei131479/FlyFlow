package cc.flyflow.inner.api.utils;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.crypto.SecureUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/12/13 21:45
 */
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class PasswordUtil {


    public static String produceFinalPassword(String password, String key) {
        String s = SecureUtil.md5(password);
        String s1 = SecureUtil.sha1(key);
        return SecureUtil.md5(CharSequenceUtil.format("{}**{}", s1, s));
    }

}

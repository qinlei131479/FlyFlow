package cc.flyflow.inner.api.utils;

import cc.flyflow.outer.api.utils.ThreadLocalUtil;
import cn.hutool.core.convert.Convert;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author xiaoge
 */
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class ThreadLocalAuthUtil {


    public static void putUserId(String userId) {
        ThreadLocalUtil.put("currentUserId", userId);
    }

    public static void putTokenValue(String userId) {
        ThreadLocalUtil.put("tokenValue", userId);
    }

    public static String getTokenValue() {
        Object o = ThreadLocalUtil.get("tokenValue");
        return Convert.toStr(o);
    }

    public static String getUserId() {
        Object o = ThreadLocalUtil.get("currentUserId");
        return Convert.toStr(o);
    }


}

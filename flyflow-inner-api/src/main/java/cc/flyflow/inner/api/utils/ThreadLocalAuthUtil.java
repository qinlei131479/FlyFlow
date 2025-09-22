package cc.flyflow.inner.api.utils;

import cc.flyflow.common.utils.ThreadLocalUtil;
import cn.hutool.core.convert.Convert;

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

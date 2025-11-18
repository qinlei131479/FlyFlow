package cc.flyflow.outer.api.utils;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.http.useragent.UserAgent;
import com.alibaba.ttl.TransmittableThreadLocal;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author xiaoge
 */
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class ThreadLocalUtil {

    private static final TransmittableThreadLocal<Dict> THREAD_LOCAL = new TransmittableThreadLocal<>();


    public static void clear() {
        THREAD_LOCAL.remove();
    }

    public static void put(String key, Object object) {
        Dict dict = THREAD_LOCAL.get();
        if (dict == null) {
            dict = new Dict();
        }
        dict.set(key, object);
        THREAD_LOCAL.set(dict);
    }

    public static Object get(String key) {
        Dict dict = THREAD_LOCAL.get();
        if (dict == null) {
            return null;
        }
        return dict.get(key);
    }

    public static void putUserAgent(UserAgent userAgent) {
        Dict dict = THREAD_LOCAL.get();
        if (dict == null) {
            dict = new Dict();
        }
        dict.set("userAgent", userAgent);
        THREAD_LOCAL.set(dict);
    }


    public static void putUserAgentStr(String userAgent) {
        Dict dict = THREAD_LOCAL.get();
        if (dict == null) {
            dict = new Dict();
        }
        dict.set("userAgentStr", userAgent);
        THREAD_LOCAL.set(dict);
    }


    public static void putIp(String userAgent) {
        Dict dict = THREAD_LOCAL.get();
        if (dict == null) {
            dict = new Dict();
        }
        dict.set("clientIp", userAgent);
        THREAD_LOCAL.set(dict);
    }

    /**
     * 页面来源 PC or H5
     *
     * @param requestFrom
     */
    public static void putRequestFrom(String requestFrom) {
        Dict dict = THREAD_LOCAL.get();
        if (dict == null) {
            dict = new Dict();
        }
        dict.set("requestFrom", requestFrom);
        THREAD_LOCAL.set(dict);
    }


    public static UserAgent getUserAgent() {
        Dict dict = THREAD_LOCAL.get();
        if (dict == null) {
            return null;
        }
        Object o = dict.get("userAgent");
        if (o == null) {
            return null;
        }
        return (UserAgent) o;
    }


    public static String getClientIp() {
        Dict dict = THREAD_LOCAL.get();
        if (dict == null) {
            return null;
        }
        Object o = dict.get("clientIp");
        if (o == null) {
            return null;
        }
        return Convert.toStr(o);
    }

    public static String getRequestFrom() {
        Dict dict = THREAD_LOCAL.get();
        if (dict == null) {
            return null;
        }
        Object o = dict.get("requestFrom");
        if (o == null) {
            return null;
        }
        return Convert.toStr(o);
    }


    public static String getUserAgentStr() {
        Dict dict = THREAD_LOCAL.get();
        if (dict == null) {
            return null;
        }
        Object o = dict.get("userAgentStr");
        if (o == null) {
            return null;
        }
        return Convert.toStr(o);
    }

}

package cc.flyflow.common.utils;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class JsonUtil {


    public static List<?> toList(Object object) {
        String jsonString = toJSONString(object);
        if (StrUtil.isBlank(jsonString)) {
            return null;
        }


        return parseArray(jsonString, Object.class);
    }

    public static <T> List<T> toList(Class<T> tClass, Object object) {
        return parseArray(toJSONString(object), tClass);
    }

    @SneakyThrows
    public static <T> List<T> parseArray(String json, Class<T> tClass) {
        return JSON.parseArray(json, tClass);
    }

    @SneakyThrows
    public static List<JSONObject> parseArray(String json) {
        return JSON.parseArray(json, JSONObject.class);
    }

    @SneakyThrows
    public static JSONArray parseOriArray(String json) {
        return JSON.parseArray(json);

    }

    @SneakyThrows
    public static JSONObject parseObject(String json) {
        if (StrUtil.isBlank(json)) {
            return null;
        }
        return JSON.parseObject(json);
    }

    @SneakyThrows
    public static <T> T parseObject(String json, Class<T> tClass) {
        if (StrUtil.isBlank(json)) {
            return null;
        }
        return JSON.parseObject(json, tClass);
    }

    @SneakyThrows
    public static <T> T parseObject(String json, TypeReference<T> tTypeReference) {
        if (StrUtil.isBlank(json)) {
            return null;
        }


        return JSON.parseObject(json, tTypeReference);
    }

    /**
     * json字符串转对象
     *
     * @param json json字符串
     * @return 对象
     */
    public static Object toObject(String json) {
        if (StrUtil.isBlank(json)) {
            return null;
        }


        String trim = StrUtil.trim(json);
        if (trim.startsWith("[") && trim.endsWith("]")) {
            return parseOriArray(trim);
        } else if (trim.startsWith("{") && trim.endsWith("}")) {
            return parseObject(trim);
        } else {
            return Convert.toStr(trim);
        }
    }

    @SneakyThrows
    public static String toJSONString(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof String) {
            return Convert.toStr(obj);
        }

        return JSON.toJSONString(obj);

    }

    public static class TypeReference<T> extends com.alibaba.fastjson2.TypeReference<T> {

    }
}

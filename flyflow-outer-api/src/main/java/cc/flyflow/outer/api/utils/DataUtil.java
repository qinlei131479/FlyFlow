package cc.flyflow.outer.api.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/20 21:09
 */
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class DataUtil {

    /**
     * 判断object是否为基本类型
     *
     * @param object
     * @return
     */
    public static boolean isBaseType(Object object) {
        Class<?> className = object.getClass();
        return (className.equals(java.lang.Integer.class) ||
                className.equals(java.lang.Byte.class) ||
                className.equals(java.lang.Long.class) ||
                className.equals(java.lang.Double.class) ||
                className.equals(java.lang.Float.class) ||
                className.equals(java.lang.Character.class) ||
                className.equals(java.lang.Short.class) ||
                className.equals(java.lang.Boolean.class));
    }
}

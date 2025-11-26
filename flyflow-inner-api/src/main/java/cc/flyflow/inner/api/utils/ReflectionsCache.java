package cc.flyflow.inner.api.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.reflections.Reflections;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/4/4 18:04
 */
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class ReflectionsCache {

    private static Reflections reflections;

    public static Reflections getReflections() {
        return reflections;
    }

    public static void setReflections(Reflections r) {
        reflections = r;
    }
}

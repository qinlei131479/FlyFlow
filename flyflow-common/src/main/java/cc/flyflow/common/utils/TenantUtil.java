package cc.flyflow.common.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.ttl.TransmittableThreadLocal;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Consumer;
import java.util.function.Supplier;

import static cc.flyflow.common.constants.FlyFlowConstant.Organization.DEFAULT_TENANT_ID;

/**
 * 租户工具
 */
@Slf4j
public class TenantUtil {

    private static final TransmittableThreadLocal<String> THREAD_LOCAL = new TransmittableThreadLocal<>();


    public static void put(String id) {
        log.debug("当前设置的租户id是：{}",id);
        THREAD_LOCAL.set(id);
    }

    public static String get() {
        String s = THREAD_LOCAL.get();
        if (StrUtil.isBlank(s)) {
            return DEFAULT_TENANT_ID;
        }
        return s;
    }

    public static void clear() {


        THREAD_LOCAL.remove();
    }


    public static <T> T setAndReverse(String tenantId, Supplier<T> supplier){
        String s = get();

        try {

            put(tenantId);
            T t = supplier.get();
            return t;

        } finally {
            put(s);
        }

    }
    public static void setAndReverse(String tenantId, Runnable runnable){
        String s = get();

        try {

            put(tenantId);

            runnable.run();

        } finally {
            put(s);
        }

    }

    public static <T> void setAndReverse(String tenantId,T t, Consumer<T> consumer){
        String s = get();

        try {
            put(tenantId);
            consumer.accept(t);
        } finally {
            put(s);
        }

    }
}

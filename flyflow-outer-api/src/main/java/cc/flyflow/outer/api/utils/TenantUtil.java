package cc.flyflow.outer.api.utils;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.ttl.TransmittableThreadLocal;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.Organization.DEFAULT_TENANT_ID;

/**
 * 租户工具
 */
@Slf4j
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class TenantUtil {

    private static final TransmittableThreadLocal<String> THREAD_LOCAL = new TransmittableThreadLocal<>();


    public static void put(String id) {
        log.debug("当前设置的租户id是：{}", id);
        THREAD_LOCAL.set(id);
    }

    public static String get() {
        String s = THREAD_LOCAL.get();
        if (CharSequenceUtil.isBlank(s)) {
            return getDefaultTenantId();
        }
        return s;
    }
    public static String getWithoutDefault() {
       return THREAD_LOCAL.get();
    }

    /**
     * 获取默认租户id
     *
     * @return
     */
    public static String getDefaultTenantId() {
        return SpringUtil.getProperty("tenant.default-value", DEFAULT_TENANT_ID);
    }

    public static void clear() {


        THREAD_LOCAL.remove();
    }


    public static <T> T setAndReverse(String tenantId, Supplier<T> supplier) {
        String s = getWithoutDefault();

        try {

            if (CharSequenceUtil.isNotBlank(tenantId)) {
                put(tenantId);
            }
            return supplier.get();

        } finally {
            put(s);
        }

    }

    public static void setAndReverse(String tenantId, Runnable runnable) {
        String s = getWithoutDefault();

        try {
            if (CharSequenceUtil.isNotBlank(tenantId)) {
                put(tenantId);
            }

            runnable.run();

        } finally {
            put(s);
        }

    }

}

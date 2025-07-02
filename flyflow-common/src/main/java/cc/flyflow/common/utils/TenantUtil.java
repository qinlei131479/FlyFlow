package cc.flyflow.common.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.ttl.TransmittableThreadLocal;
import lombok.extern.slf4j.Slf4j;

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
            return getDefaultTenantId();
        }
        return s;
    }

    /**
     * 获取默认租户id
     * @return
     */
    public static String getDefaultTenantId(){
        return SpringUtil.getProperty("tenant.default-value",DEFAULT_TENANT_ID);
    }

    public static void clear() {


        THREAD_LOCAL.remove();
    }


    public static <T> T setAndReverse(String tenantId, Supplier<T> supplier){
        String s = get();

        try {

            if(StrUtil.isNotBlank(tenantId)) {
                put(tenantId);
            }
            T t = supplier.get();
            return t;

        } finally {
            put(s);
        }

    }
    public static void setAndReverse(String tenantId, Runnable runnable){
        String s = get();

        try {
            if(StrUtil.isNotBlank(tenantId)) {
                put(tenantId);
            }

            runnable.run();

        } finally {
            put(s);
        }

    }

}

package cc.flyflow.common.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.ttl.TransmittableThreadLocal;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static cc.flyflow.common.constants.ProcessInstanceConstant.VariableKey.DEFAULT_TENANT_ID;

/**
 * 租户工具
 */
public class TenantUtil {

    private static final TransmittableThreadLocal<String> THREAD_LOCAL=new TransmittableThreadLocal<>();


    private static final Map<Long,String> MAP=new ConcurrentHashMap<>(1000);

    public static int getSize(){
        return MAP.size();
    }

    public static synchronized void put(String id){

        long threadId = Thread.currentThread().getId();
        MAP.put(threadId,id);

        THREAD_LOCAL.set(id);
    }

    public static synchronized String get(){
        String s = THREAD_LOCAL.get();
        if(StrUtil.isBlank(s)){
            return DEFAULT_TENANT_ID;
        }
        return s;
    }

    public static synchronized void clear(){

        long threadId = Thread.currentThread().getId();

        MAP.remove(threadId);

        THREAD_LOCAL.remove();
    }
}

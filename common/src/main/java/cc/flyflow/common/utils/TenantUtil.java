package cc.flyflow.common.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.ttl.TransmittableThreadLocal;

import static cc.flyflow.common.constants.FlyFlowConstant.Organization.DEFAULT_TENANT_ID;

/**
 * 租户工具
 */
public class TenantUtil {

    private static final TransmittableThreadLocal<String> THREAD_LOCAL=new TransmittableThreadLocal<>();



    public static synchronized void put(String id){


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


        THREAD_LOCAL.remove();
    }
}

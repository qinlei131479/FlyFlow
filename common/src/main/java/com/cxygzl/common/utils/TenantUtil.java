package com.cxygzl.common.utils;

import cn.hutool.core.util.StrUtil;

/**
 * 租户工具
 */
public class TenantUtil {

    private static final ThreadLocal<String> THREAD_LOCAL=new ThreadLocal<>();

    public static void put(String id){

        THREAD_LOCAL.set(id);
    }

    public static String get(){
        String s = THREAD_LOCAL.get();
        if(StrUtil.isBlank(s)){
            return "-1";
        }
        return s;
    }

    public static void clear(){
        THREAD_LOCAL.set(null);
    }
}

package com.cxygzl.common.utils;

import cn.hutool.core.util.ReUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DateUtil {

    public static boolean isDate(String s){
        if(StrUtil.isBlank(s)){
            return false;
        }

        return ReUtil.isMatch("^\\d{4}-\\d{2}-\\d{2}$",s);
    }
    public static boolean isDateTime(String s){
        if(StrUtil.isBlank(s)){
            return false;
        }

        return ReUtil.isMatch("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}(:\\d{2})$",s);
    }
    public static boolean isTime(String s){
        if(StrUtil.isBlank(s)){
            return false;
        }

        return ReUtil.isMatch("^\\d{2}:\\d{2}:\\d{2}$",s);
    }

}

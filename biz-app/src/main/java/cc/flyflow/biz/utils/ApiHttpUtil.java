package cc.flyflow.biz.utils;

import cc.flyflow.common.utils.HttpUtil;
import cn.hutool.extra.spring.SpringUtil;

import java.util.HashMap;
import java.util.Map;

public class ApiHttpUtil {

    public static String getBaseUrl() {
       return SpringUtil.getProperty("api.http.baseUrl");
    }


    public static String post(Object object, String url) {

        String baseUrl = getBaseUrl();

        Map<String, String> headerParamMap=new HashMap<>();

        return HttpUtil.post(object, url, baseUrl, null,headerParamMap);


    }







}

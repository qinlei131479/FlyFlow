package cc.flyflow.biz.utils;

import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.inner.api.utils.ThreadLocalAuthUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;

import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

public class ApiHttpUtil {

    public static String getBaseUrl() {
       return SpringUtil.getProperty("api.http.baseUrl");
    }


    public static String post(Object object, String url) {

        String baseUrl = getBaseUrl();

        Map<String, String> headerParamMap=new HashMap<>();
        //TODO 根据不同的系统来修改请求头传递token
        String tokenValue = ThreadLocalAuthUtil.getTokenValue();
        StaticLog.info("token值：{}",tokenValue);
        headerParamMap.put("Authorization",StrUtil.format("{} {}","Bearer", tokenValue));

        return HttpUtil.post(object, url, baseUrl, null,headerParamMap);


    }


    public static String get(Map<String,Object> paramMap, String url) {


        String baseUrl = getBaseUrl();

        String s = URLUtil.buildQuery(paramMap, Charset.defaultCharset());

        HashMap<String, String> headerParamMap = new HashMap<>();
        //TODO 根据不同的系统来修改请求头传递token
        String tokenValue = ThreadLocalAuthUtil.getTokenValue();
        StaticLog.info("token值：{}",tokenValue);

        headerParamMap.put("Authorization",StrUtil.format("{} {}","Bearer", tokenValue));
        return HttpUtil.get(StrUtil.isBlank(s)?url:StrUtil.format("{}?{}",url,s), baseUrl, null, headerParamMap);


    }







}

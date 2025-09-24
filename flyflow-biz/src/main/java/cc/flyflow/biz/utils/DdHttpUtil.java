package cc.flyflow.biz.utils;

import cc.flyflow.common.dto.R;
import cc.flyflow.common.sync.api.third.LoginApi;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.core.env.Environment;

public class DdHttpUtil {

    public static String getBaseUrl() {
        Environment environment = SpringUtil.getBean(Environment.class);
        String bizUrl = environment.getProperty("dd.url");
        return bizUrl;
    }


    public static String post(Object object, String url) {

        String baseUrl = getBaseUrl();


        return HttpUtil.post(object, url, baseUrl, TenantUtil.get());
    }

    public static String get(String url) {

        String baseUrl = getBaseUrl();


        return HttpUtil.get(url, baseUrl, TenantUtil.get());

    }

    /**
     * 小程序--根据code获取用户id
     *
     * @param authCode
     * @return
     */
    public static R<String> getUserIdByCodeAtMiniApp(String authCode) {

        LoginApi bean = SpringUtil.getBean(LoginApi.class);
        String userIdByScanCode = bean.getUserIdByScanCode(authCode);
        return R.success(userIdByScanCode);
//
//        String s = get("/user/getUserIdByCodeAtMiniApp?authCode=" + authCode);
//        return JsonUtil.parseObject(s, new JsonUtil.TypeReference<R<String>>() {
//        });
    }

}

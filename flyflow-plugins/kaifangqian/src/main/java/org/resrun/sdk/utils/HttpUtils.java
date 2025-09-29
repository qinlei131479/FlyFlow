package org.resrun.sdk.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;

import java.util.Map;

public class HttpUtils {

    //    public static final String TOKEN = "SESSION";
    public static final String TOKEN = "token";


    public static void main(String[] args) {
        String url = "https://scpic.chinaz.net/files/default/imgs/2023-01-03/e0f209137275d9b1.jpg";
        download(url);
    }


    public static String executePost(String url, String jsonParam, Map<String, String> headers) throws Exception {

        HttpRequest httpRequest = HttpRequest.post(url)
                .body(jsonParam);
        if (headers != null) {
            for (String key : headers.keySet()) {
                String value = headers.get(key);
                httpRequest.header(key, value);
            }
        }
        HttpResponse httpResponse = httpRequest.execute();
        return httpResponse.body();

    }


    public static byte[] download(String url) {

        return HttpUtil.downloadBytes(url);

    }


}

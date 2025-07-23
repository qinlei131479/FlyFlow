package cc.flyflow.common.utils;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.HttpSettingData;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import com.yomahub.tlog.context.TLogContext;
import com.yomahub.tlog.hutoolhttp.TLogHutoolhttpInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class HttpUtil {


    private static TLogHutoolhttpInterceptor tLogHutoolhttpInterceptor = new TLogHutoolhttpInterceptor();
    /**
     * 请求超时时间
     */
    public static final int TIME_OUT = 60000;


    public static String post(Object object, String url, String baseUrl, String tenantId) {


        return post(object, url, baseUrl, tenantId, null);

    }


    public static String post(Object object, String url, String baseUrl, String tenantId, Map<String, String> headerParamMap) {


        return post(StrUtil.format("{}{}", baseUrl, url), headerParamMap, object, tenantId);

    }


    public static String post(String url, Map<String, String> headerParamMap, Object bodyMap, String tenantId) {
        log.info("请求地址：{}  请求头：{} 请求体：{} 租户id:{}", url, JsonUtil.toJSONString(headerParamMap),
                JsonUtil.toJSONString(bodyMap), tenantId);
        if (headerParamMap == null) {
            headerParamMap = new HashMap<>();
        }
        String result = null;
        try {
            String value = TenantUtil.get();
            if (StrUtil.isNotBlank(tenantId)) {
                value = tenantId;
            }


            HttpResponse httpResponse = HttpRequest.post(url)
                    //头信息，多个头信息多次调用此方法即可
                    .header(Header.USER_AGENT,
                            ThreadLocalUtil.getUserAgentStr() + " " + FlyFlowConstant.VariableKey.SYS_CODE)
                    .header(FlyFlowConstant.VariableKey.HTTP_HEADER_TENANT_ID_KEY, value)
                    //设置租户id
                    .headerMap(headerParamMap, true)
                    .body(JsonUtil.toJSONString(bodyMap))
                    //连接超时
                    .setConnectionTimeout(10000)
                    //读取超时
                    .setReadTimeout(TIME_OUT)

                    .addInterceptor(tLogHutoolhttpInterceptor)
                    .execute();
            int status = httpResponse.getStatus();

            result = httpResponse.body();
            log.info("  返回值:{}  状态码：{}", result, status);
            if (HttpStatus.HTTP_OK != status) {
                return null;
            }

        } catch (Exception e) {
            log.error("POST异常", e);
        }
        return result;
    }


    public static String get(String url, String baseUrl, String tenantId,Map<String, String> headerParamMap) {
        log.info("get请求地址：{} {} 租户id:{}", url, baseUrl, tenantId);

        String value = TenantUtil.get();
        if (StrUtil.isNotBlank(tenantId)) {
            value = tenantId;
        }


        String body = HttpRequest
                .get(StrUtil.format("{}{}", baseUrl, url))
                //头信息，多个头信息多次调用此方法即可
                .header(Header.USER_AGENT,
                        ThreadLocalUtil.getUserAgentStr() + " " + FlyFlowConstant.VariableKey.SYS_CODE)
                .header(FlyFlowConstant.VariableKey.HTTP_HEADER_TENANT_ID_KEY, value)
                .headerMap(headerParamMap, true)

                .timeout(TIME_OUT)
                .addInterceptor(tLogHutoolhttpInterceptor).execute().body();
        log.info("Get请求返回值：{}",body);
        return body;
    }
    public static String get(String url, String baseUrl, String tenantId) {

      return get(url,baseUrl,tenantId,new HashMap<>());


    }

    public static void checkResult(String json) {
        if (StrUtil.isBlank(json)) {
            throw new RuntimeException("请求异常");
        }
        R r = JsonUtil.parseObject(json, R.class);
        checkResult(r);
    }

    public static void checkResult(R r) {

        if (!r.isOk()) {
            throw new RuntimeException(r.getMsg());
        }
    }

    /**
     * 流程扩展请求
     *
     * @param httpSetting
     * @param paramMap
     * @param flowId
     * @param processInstanceId
     * @param messageNotifyId
     * @param cancel
     * @param extraMap
     * @param tenantId
     * @param nodeId
     * @param nodeType
     * @param processUniqueId
     * @param parentProcessInstanceId
     * @return
     */
    public static String flowExtensionHttpRequest(HttpSetting httpSetting, Map<String, Object> paramMap, String flowId,
                                                  String processInstanceId, String messageNotifyId, Boolean cancel,
                                                  Map<String, Object> extraMap, String tenantId, String nodeId,
                                                  Integer nodeType, String processUniqueId, String parentProcessInstanceId) {
        Map<String, String> headerParamMap = new HashMap<>();
        {
            List<HttpSettingData> headerSetting = httpSetting.getHeader();
            if (headerSetting == null) {
                headerSetting = new ArrayList<>();
            }
            for (HttpSettingData httpSettingData : headerSetting) {
                String field = httpSettingData.getField();
                if (StrUtil.isBlank(field)) {
                    continue;
                }
                if (httpSettingData.getValueMode()) {
                    headerParamMap.put(field, httpSettingData.getValue());
                } else if(paramMap!=null){
                    Object object = paramMap.get(httpSettingData.getValue());
                    headerParamMap.put(field, object == null ? null : (object instanceof String ? Convert.toStr(object) : JsonUtil.toJSONString(object)));
                }
            }



        }
        Map<String, Object> bodyMap = new HashMap<>();
        {
            //存入默认值
            bodyMap.put("flyflowTraceId", TLogContext.getTraceId());
            bodyMap.put("flowId", flowId);
            bodyMap.put("parentProcessInstanceId", parentProcessInstanceId);
            bodyMap.put("processInstanceId", processInstanceId);
            bodyMap.put("messageNotifyId", messageNotifyId);
            bodyMap.put("nodeId", nodeId);
            bodyMap.put("processUniqueId", processUniqueId);
            bodyMap.put("nodeType", nodeType);
            bodyMap.put("isCancel", cancel);
            //http状态初始化 根据这个状态 可判断是否回滚了  然后处理业务数据
            bodyMap.put("flyflowHttpBizStatus", FlyFlowConstant.HttpRequestBizStatus.INIT);

            if (extraMap != null) {
                bodyMap.putAll(extraMap);
            }
            List<HttpSettingData> bodySetting = httpSetting.getBody();
            if (bodySetting == null) {
                bodySetting = new ArrayList<>();
            }
            for (HttpSettingData httpSettingData : bodySetting) {
                String field = httpSettingData.getField();
                if (StrUtil.isBlank(field)) {
                    continue;
                }
                if (httpSettingData.getValueMode()) {
                    bodyMap.put(field, httpSettingData.getValue());
                } else if(paramMap!=null){
                    Object object = paramMap.get(httpSettingData.getValue());
                    bodyMap.put(field, object == null ? null : (object instanceof String ?
                            Convert.toStr(object) : JsonUtil.toJSONString(object)));
                }
            }

        }
        log.info("[HTTP] url：{} 请求头：{} 请求体：{} ", httpSetting.getUrl(), JsonUtil.toJSONString(headerParamMap), JsonUtil.toJSONString(bodyMap));
        //通过事务来处理： 触发器 监听器等业务如果已经发送给了某个系统，则需要回滚的时候，需要通知给对应的系统
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            // 注册事务同步
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) {
                        log.info("事务已回滚");
                        bodyMap.put("flyflowHttpBizStatus", FlyFlowConstant.HttpRequestBizStatus.ROLL_BACK);
                        try {
                            HttpUtil.post(httpSetting.getUrl(), headerParamMap, bodyMap, tenantId);
                        } catch (Exception e) {
                            log.error("事务回滚通知业务接口失败：",e);
                        }

                    } else if (status == STATUS_COMMITTED) {
                        log.info("事务已提交");
                    }
                }
            });
        }


        String post = HttpUtil.post(httpSetting.getUrl(), headerParamMap, bodyMap, tenantId);
        log.info("[HTTP]请求返回值：{}",post);
        return post;

    }
}

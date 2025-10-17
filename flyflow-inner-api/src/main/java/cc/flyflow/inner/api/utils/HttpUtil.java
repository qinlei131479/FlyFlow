package cc.flyflow.inner.api.utils;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.outer.api.utils.ThreadLocalUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import com.yomahub.tlog.context.TLogContext;
import com.yomahub.tlog.hutoolhttp.TLogHutoolhttpInterceptor;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
@Slf4j
public class HttpUtil {


    /**
     * 请求超时时间
     */
    public static final int TIME_OUT = 60000;
    private static TLogHutoolhttpInterceptor tLogHutoolhttpInterceptor = new TLogHutoolhttpInterceptor();

    public static String post(Object object, String url, String baseUrl, String tenantId) {


        return post(object, url, baseUrl, tenantId, null);

    }


    public static String post(Object object, String url, String baseUrl, String tenantId, Map<String, String> headerParamMap) {


        return post(CharSequenceUtil.format("{}{}", baseUrl, url), headerParamMap, object, tenantId);

    }


    public static String post(String url, Map<String, String> headerParamMap, Object bodyMap, String tenantId) {
        log.info("请求地址：{}  请求头：{} 请求体：{} 租户id:{}", url, JsonUtil.toJSONString(headerParamMap),
                JsonUtil.toJSONString(bodyMap), tenantId);
        if (headerParamMap == null) {
            headerParamMap = new HashMap<>();
        }
        String result = null;

        String value = TenantUtil.get();
        if (CharSequenceUtil.isNotBlank(tenantId)) {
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
        log.info("返回值:{}  状态码：{}", result, status);
        if (HttpStatus.HTTP_OK != status) {
            throw new BusinessException("接口请求失败，状态码:" + status);
        }


        return result;
    }


    public static String get(String url, String baseUrl, String tenantId, Map<String, String> headerParamMap) {
        log.info("get请求地址：{} {} 租户id:{}", url, baseUrl, tenantId);

        String value = TenantUtil.get();
        if (CharSequenceUtil.isNotBlank(tenantId)) {
            value = tenantId;
        }


        String body = HttpRequest
                .get(CharSequenceUtil.format("{}{}", baseUrl, url))
                //头信息，多个头信息多次调用此方法即可
                .header(Header.USER_AGENT,
                        ThreadLocalUtil.getUserAgentStr() + " " + FlyFlowConstant.VariableKey.SYS_CODE)
                .header(FlyFlowConstant.VariableKey.HTTP_HEADER_TENANT_ID_KEY, value)
                .headerMap(headerParamMap, true)

                .timeout(TIME_OUT)
                .addInterceptor(tLogHutoolhttpInterceptor).execute().body();
        log.info("Get请求返回值：{}", body);
        return body;
    }

    public static String get(String url, String baseUrl, String tenantId) {

        return get(url, baseUrl, tenantId, new HashMap<>());


    }


    public static void checkResult(R<?> r) {

        if (!r.isOk()) {
            throw new BusinessException(r.getMsg());
        }
    }

    /**
     * 流程扩展请求
     *
     * @param extensionHttpRequestParams@return
     */
    public static String flowExtensionHttpRequest(ExtensionHttpRequestParams extensionHttpRequestParams) {
        Map<String, String> headerParamMap = new HashMap<>();

        List<HttpSettingData> headerSetting = CollUtil.newArrayList(extensionHttpRequestParams.httpSetting().getHeader());


        for (HttpSettingData httpSettingData : headerSetting) {
            String field = httpSettingData.getField();
            if (CharSequenceUtil.isBlank(field)) {
                continue;
            }
            if (httpSettingData.getValueMode().booleanValue()) {
                headerParamMap.put(field, httpSettingData.getValue());
            } else if (extensionHttpRequestParams.paramMap() != null) {
                Object object = extensionHttpRequestParams.paramMap().get(httpSettingData.getValue());
                headerParamMap.put(field, JsonUtil.toJSONString(object));
            }
        }


        Map<String, Object> bodyMap = new HashMap<>();

        //存入默认值
        bodyMap.put("flyflowTraceId", TLogContext.getTraceId());
        bodyMap.put("flowId", extensionHttpRequestParams.flowId());
        bodyMap.put("parentProcessInstanceId", extensionHttpRequestParams.parentProcessInstanceId());
        bodyMap.put("processInstanceId", extensionHttpRequestParams.processInstanceId());
        bodyMap.put("messageNotifyId", extensionHttpRequestParams.messageNotifyId());
        bodyMap.put("nodeId", extensionHttpRequestParams.nodeId());
        bodyMap.put("processUniqueId", extensionHttpRequestParams.processUniqueId());
        bodyMap.put("nodeType", extensionHttpRequestParams.nodeType());
        bodyMap.put("isCancel", extensionHttpRequestParams.cancel());
        bodyMap.put("nodeUniqueId", extensionHttpRequestParams.nodeUniqueId());
        //http状态初始化 根据这个状态 可判断是否回滚了  然后处理业务数据
        bodyMap.put("flyflowHttpBizStatus", FlyFlowConstant.HttpRequestBizStatus.INIT);

        if (extensionHttpRequestParams.extraMap() != null) {
            bodyMap.putAll(extensionHttpRequestParams.extraMap());
        }

        List<HttpSettingData> bodySetting = CollUtil.newArrayList(extensionHttpRequestParams.httpSetting().getBody());

        for (HttpSettingData httpSettingData : bodySetting) {
            String field = httpSettingData.getField();
            if (CharSequenceUtil.isBlank(field)) {
                continue;
            }
            if (httpSettingData.getValueMode().booleanValue()) {
                bodyMap.put(field, httpSettingData.getValue());
            } else if (extensionHttpRequestParams.paramMap() != null) {
                Object object = extensionHttpRequestParams.paramMap().get(httpSettingData.getValue());
                bodyMap.put(field, JsonUtil.toJSONString(object));
            }
        }

        log.info("[HTTP] url：{} 请求头：{} 请求体：{} ", extensionHttpRequestParams.httpSetting().getUrl(), JsonUtil.toJSONString(headerParamMap), JsonUtil.toJSONString(bodyMap));
        //通过事务来处理： 触发器 监听器等业务如果已经发送给了某个系统，则需要回滚的时候，需要通知给对应的系统
        handleExceptionRequest(extensionHttpRequestParams, bodyMap, headerParamMap);


        String post = HttpUtil.post(extensionHttpRequestParams.httpSetting().getUrl(), headerParamMap, bodyMap, extensionHttpRequestParams.tenantId());
        log.info("[HTTP]请求返回值：{}", post);
        return post;

    }

    /**
     * 处理异常事务回滚 重新调用
     *
     * @param extensionHttpRequestParams
     * @param bodyMap
     * @param headerParamMap
     */
    private static void handleExceptionRequest(ExtensionHttpRequestParams extensionHttpRequestParams, Map<String, Object> bodyMap, Map<String, String> headerParamMap) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            // 注册事务同步
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) {
                        log.info("事务已回滚");
                        bodyMap.put("flyflowHttpBizStatus", FlyFlowConstant.HttpRequestBizStatus.ROLL_BACK);
                        try {
                            HttpUtil.post(extensionHttpRequestParams.httpSetting().getUrl(), headerParamMap, bodyMap, extensionHttpRequestParams.tenantId());
                        } catch (Exception e) {
                            log.error("事务回滚通知业务接口失败：", e);
                        }

                    } else if (status == STATUS_COMMITTED) {
                        log.info("事务已提交");
                    }
                }
            });
        }
    }

    public static record ExtensionHttpRequestParams(HttpSetting httpSetting, Map<String, Object> paramMap,
                                                    String flowId, String processInstanceId, String messageNotifyId,
                                                    Boolean cancel, Map<String, Object> extraMap, String tenantId,
                                                    String nodeId, Integer nodeType, String processUniqueId,
                                                    String parentProcessInstanceId,

                                                    String nodeUniqueId) {
    }
}

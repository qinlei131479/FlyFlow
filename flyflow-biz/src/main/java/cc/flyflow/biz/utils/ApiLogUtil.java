package cc.flyflow.biz.utils;

import cc.flyflow.biz.entity.ApiLog;
import cc.flyflow.biz.service.IApiLogService;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.outer.api.utils.ThreadLocalUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.useragent.Browser;
import cn.hutool.http.useragent.OS;
import cn.hutool.http.useragent.Platform;
import cn.hutool.http.useragent.UserAgent;
import com.yomahub.tlog.context.TLogContext;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ArrayBlockingQueue;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/11/26 21:17
 */
@Slf4j
public class ApiLogUtil {

    //存放队列的
    //TODO  建议存入mq异步消费  并且根据流程实例id进行分组顺序消费
    private static final ArrayBlockingQueue<ApiLog> SAVE_LOG_ARRAY_BLOCKING_QUEUE =
            new ArrayBlockingQueue<>(10000);

    private static final ArrayBlockingQueue<ApiLog> UPDATE_RESULT_ARRAY_BLOCKING_QUEUE =
            new ArrayBlockingQueue<>(10000);

    static {
        ThreadUtil.execute(() -> {
            try {
                while (true) {
                    ApiLog take = SAVE_LOG_ARRAY_BLOCKING_QUEUE.take();


                    //这里是同步的 因为要修改结果
                    IApiLogService apiLogService = SpringUtil.getBean(IApiLogService.class);
                    apiLogService.save(take);

                }
            } catch (InterruptedException e) {
                log.error("线程里消费变量变化队列数据失败：", e);
            }
        });
        ThreadUtil.execute(() -> {
            try {
                while (true) {
                    ApiLog take = UPDATE_RESULT_ARRAY_BLOCKING_QUEUE.take();
                    //这里是同步的 因为要修改结果
                    IApiLogService apiLogService = SpringUtil.getBean(IApiLogService.class);
                    apiLogService.updateChain()
                            .eq(ApiLog::getTraceId, take.getTraceId())
                            .eq(ApiLog::getTenantId, take.getTenantId())
                            .set(ApiLog::getSuccess, take.getSuccess())
                            .update();

                }
            } catch (InterruptedException e) {
                log.error("线程里消费变量变化队列数据失败：", e);
            }
        });
    }

    /**
     * 记录日志入库
     *
     * @param writeApiLogParam
     */
    @SneakyThrows
    public static void write(WriteApiLogParam writeApiLogParam) {


        UserAgent userAgent = ThreadLocalUtil.getUserAgent();

        OS os = userAgent.getOs();
        String osVersion = userAgent.getOsVersion();
        Browser browser = userAgent.getBrowser();

        Platform platform = userAgent.getPlatform();

        ApiLog apiLog = new ApiLog();
        apiLog.setFlowId(writeApiLogParam.flowId());
        apiLog.setProcessInstanceId(writeApiLogParam.processInstanceId());
        apiLog.setNodeId(writeApiLogParam.nodeId());
        apiLog.setUserId(writeApiLogParam.userId());
        apiLog.setTaskId(writeApiLogParam.taskId());
        apiLog.setUniqueId(writeApiLogParam.uniqueId());
        apiLog.setTenantId(TenantUtil.get());
        apiLog.setTitle(writeApiLogParam.title());
        apiLog.setDesc(writeApiLogParam.desc());
        apiLog.setIp(ThreadLocalUtil.getClientIp());
        apiLog.setOs(os.getName());
        apiLog.setOsVersion(osVersion);
        apiLog.setBrowserName(browser.getName());
        apiLog.setSuccess(writeApiLogParam.success());
        apiLog.setTraceId(TLogContext.getTraceId());
        apiLog.setPlatformName(platform.getName());

        SAVE_LOG_ARRAY_BLOCKING_QUEUE.put(apiLog);


    }

    /**
     * 修改请求结果
     *
     * @param traceId
     * @param result
     */
    @SneakyThrows
    public static void updateResult(String traceId, boolean result) {

        ApiLog apiLog = new ApiLog();

        apiLog.setTenantId(TenantUtil.get());
        apiLog.setTraceId(traceId);
        apiLog.setSuccess(result);
        apiLog.setIp(ThreadLocalUtil.getClientIp());

        UPDATE_RESULT_ARRAY_BLOCKING_QUEUE.put(apiLog);
    }

    public static record WriteApiLogParam(String flowId, String processInstanceId, String nodeId, String userId,
                                          String taskId, String uniqueId, String title, String desc, Boolean success) {
    }
}

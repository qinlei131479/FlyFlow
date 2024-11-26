package cc.flyflow.biz.utils;

import cc.flyflow.biz.entity.ApiLog;
import cc.flyflow.biz.service.IApiLogService;
import cc.flyflow.common.utils.ThreadLocalUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.useragent.Browser;
import cn.hutool.http.useragent.OS;
import cn.hutool.http.useragent.Platform;
import cn.hutool.http.useragent.UserAgent;
import com.yomahub.tlog.context.TLogContext;

import java.util.concurrent.Executor;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/26 21:17
 */
public class ApiLogUtil {

    /**
     * 记录日志入库
     * @param flowId
     * @param processInstanceId
     * @param nodeId
     * @param userId
     * @param taskId
     * @param flowUniqueId
     * @param title
     * @param desc
     * @param success
     */
    public static void write(String flowId,String processInstanceId,String nodeId,
                             String userId,String taskId,String flowUniqueId,
                             String title,String desc,

                             Boolean success
    ){


        UserAgent userAgent = ThreadLocalUtil.getUserAgent();

        OS os = userAgent.getOs();
        String osVersion = userAgent.getOsVersion();
        Browser browser = userAgent.getBrowser();

        Platform platform = userAgent.getPlatform();

        ApiLog apiLog=new ApiLog();
        apiLog.setFlowId(flowId);
        apiLog.setProcessInstanceId(processInstanceId);
        apiLog.setNodeId(nodeId);
        apiLog.setUserId(userId);
        apiLog.setTaskId(taskId);
        apiLog.setFlowUniqueId(flowUniqueId);
        apiLog.setTitle(title);
        apiLog.setDesc(desc);
        apiLog.setIp(ThreadLocalUtil.getClientIp());
        apiLog.setOs(os.getName());
        apiLog.setOsVersion(osVersion);
        apiLog.setBrowserName(browser.getName());
        apiLog.setSuccess(success);
        apiLog.setTraceId(TLogContext.getTraceId());
        apiLog.setPlatformName(platform.getName());
        Executor executor = SpringUtil.getBean("flyflowThreadPoolConfig", Executor.class);
        executor.execute(()->{
            IApiLogService apiLogService = SpringUtil.getBean(IApiLogService.class);
            apiLogService.save(apiLog);
        });


    }

}

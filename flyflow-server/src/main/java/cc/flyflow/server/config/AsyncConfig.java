package cc.flyflow.server.config;

import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;

import java.lang.reflect.Method;
import java.util.concurrent.Executor;

/**
 * 自定义线程池配置
 *
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/7/6 8:19
 */
@Configuration
@EnableAsync
@Slf4j
public class AsyncConfig implements AsyncConfigurer {

    @Resource
    private Executor flyflowThreadPoolConfig;

    @Override
    public Executor getAsyncExecutor() {
        return flyflowThreadPoolConfig;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (Throwable ex, Method method, Object... params) -> {
            log.error(StrUtil.format("异步线程池异常,方法名:{} 参数：{}", method.getName(), JsonUtil.toJSONString(params)), ex);
        };
    }
}

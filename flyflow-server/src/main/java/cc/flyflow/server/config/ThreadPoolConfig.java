package cc.flyflow.server.config;

import cn.hutool.core.thread.NamedThreadFactory;
import com.alibaba.ttl.threadpool.TtlExecutors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @author zhj
 * @version 1.0
 * @date 2024/10/16 15:47
 */
@Slf4j
@Configuration
public class ThreadPoolConfig {
    //参数初始化
    private static final int CPU_COUNT = Runtime.getRuntime().availableProcessors();
    //核心线程数量大小
    private static final int CORE_POOL_SIZE = Math.max(2, Math.min(CPU_COUNT - 1, 4));
    //线程池最大容纳线程数
    private static final int MAX_POOL_SIZE = CPU_COUNT * 2 + 1;
    //阻塞队列
    private static final int WORK_QUEUE = 100;
    //线程空闲后的存活时长
    private static final int KEEP_ALIVE_TIME = 60;

    @Bean("flyflowThreadPoolConfig")
    @Primary
    public Executor buildAsyncExecutorPool() {

        log.info("CPU数量：{}",CPU_COUNT);

        //jdk17 启用如下代码
        //----------------------------------------------------------------
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(CORE_POOL_SIZE, MAX_POOL_SIZE, KEEP_ALIVE_TIME,
                TimeUnit.SECONDS, new LinkedBlockingQueue<>(WORK_QUEUE), new NamedThreadFactory("flyflow-thread" +
                "-pool-", false),
                new ThreadPoolExecutor.CallerRunsPolicy());
        return TtlExecutors.getTtlExecutor(threadPoolExecutor);


        //----------------------------------------------------------------


    }

}

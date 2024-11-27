package cc.flyflow.web.config;

import org.springframework.boot.web.embedded.tomcat.TomcatProtocolHandlerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.concurrent.*;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/10/16 15:47
 */
@Configuration
public class ThreadPoolConfig {
    //参数初始化
    private static final int CPU_COUNT = Runtime.getRuntime().availableProcessors();
    //核心线程数量大小
    private static final int corePoolSize = Math.max(2, Math.min(CPU_COUNT-1,4));
    //线程池最大容纳线程数
    private static final int maxPoolSize = CPU_COUNT * 2 + 1;
    //阻塞队列
    private static final int workQueue = 20;
    //线程空闲后的存活时长
    private static final int keepAliveTime = 30;

    @Bean("flyflowThreadPoolConfig")
    @Primary
    public Executor buildAsyncExecutorPool() {
        //此处引入虚拟线程
//        ThreadFactory factory = Thread.ofVirtual().name("flyflow-virtual-thread-",0).factory();
//        ThreadPoolExecutor threadPoolTaskExecutor = new ThreadPoolExecutor(corePoolSize,maxPoolSize,keepAliveTime,
//                TimeUnit.SECONDS,new LinkedBlockingQueue<>(workQueue),factory,
//                new ThreadPoolExecutor.CallerRunsPolicy());



        //虚拟线程 占用资源小
        ThreadFactory factory = Thread.ofVirtual().name("flyflow-inner-",0).factory();
        return Executors.newFixedThreadPool(100,factory);
    }

    /**
     * 此处是为了让tomcat启用虚拟线程接收数据
     * https://blog.csdn.net/m0_53928179/article/details/136785009
     * @return
     */
    @Bean
    public TomcatProtocolHandlerCustomizer<?> protocolHandlerVirtualThreadExecutorCustomizer() {
        ThreadFactory factory = Thread.ofVirtual().name("flyflow-tomcat-",0).factory();
        return protocolHandler -> protocolHandler.setExecutor(Executors.newFixedThreadPool(1000,factory));
    }

}

package cc.flyflow.biz.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Configuration
public class BeanConfig {

    @Bean("threadPoolCommon")
    public Executor threadPool(){
        return new ThreadPoolExecutor(5,10,10, TimeUnit.MINUTES,new ArrayBlockingQueue<>(100));
    }

}

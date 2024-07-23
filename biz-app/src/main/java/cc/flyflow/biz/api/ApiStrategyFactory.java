package cc.flyflow.biz.api;

import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Slf4j
public class ApiStrategyFactory {

    private static final Map<String, ApiStrategy> STRATEGY_CONCURRENT_HASH_MAP = new ConcurrentHashMap<>();

    /**
     * 提供获取策略的方法
     *
     * @param key
     * @return
     */
    public static ApiStrategy getStrategy() {
        Environment environment = SpringUtil.getBean(Environment.class);
        String property = environment.getProperty("api.ori", "local");
        ApiStrategy apiStrategy = STRATEGY_CONCURRENT_HASH_MAP.get(property);
        log.info("当前api接口配置：{} 类：{}",property,apiStrategy.getClass().getCanonicalName());

        return apiStrategy;
    }

    /**
     * 在Bean属性初始化后执行该方法
     *
     * @param key                  批次类型枚举
     * @param apiStrategy 表达式处理接口
     */
    public static void register(String key, ApiStrategy apiStrategy) {
        log.info("注册策略：{} 类型:{}", key,apiStrategy.getClass().getCanonicalName());
        STRATEGY_CONCURRENT_HASH_MAP.put(key, apiStrategy);
    }




}

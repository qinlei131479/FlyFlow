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

        return apiStrategy;
    }

    /**
     * 在Bean属性初始化后执行该方法
     *
     * @param key                  批次类型枚举
     * @param apiStrategy 表达式处理接口
     */
    public static void register(String key, ApiStrategy apiStrategy) {
        STRATEGY_CONCURRENT_HASH_MAP.put(key, apiStrategy);
    }




}

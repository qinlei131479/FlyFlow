package cc.flyflow.auth.strategy;

import cn.hutool.extra.spring.SpringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author xiaoge
 */
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
@Slf4j
public class LoginStrategyFactory {

    private static final Map<String, LoginStrategy> STRATEGY_CONCURRENT_HASH_MAP = new ConcurrentHashMap<>();

    /**
     * 提供获取策略的方法
     *
     * @return
     */
    public static LoginStrategy getStrategy() {
        Environment environment = SpringUtil.getBean(Environment.class);
        String property = environment.getProperty("api.ori", "local");
        return STRATEGY_CONCURRENT_HASH_MAP.get(property);
    }

    /**
     * 在Bean属性初始化后执行该方法
     *
     * @param key           批次类型枚举
     * @param loginStrategy 表达式处理接口
     */
    public static void register(String key, LoginStrategy loginStrategy) {
        STRATEGY_CONCURRENT_HASH_MAP.put(key, loginStrategy);
    }


}

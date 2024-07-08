package cc.flyflow.biz.strategy.report;

import cn.hutool.extra.spring.SpringUtil;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class ReportStrategyFactory {

    private static final Map<String, ReportStrategy> STRATEGY_CONCURRENT_HASH_MAP = new ConcurrentHashMap<>();

    /**
     * 提供获取策略的方法
     *
     * @return
     */
    public static ReportStrategy getStrategy() {
        String key = SpringUtil.getProperty("report.store");
        ReportStrategy sendService = STRATEGY_CONCURRENT_HASH_MAP.get(key);
        return sendService;
    }

    /**
     * 在Bean属性初始化后执行该方法
     *
     * @param key                  批次类型枚举
     * @param nodeConditionHandler 表达式处理接口
     */
    public static void register(String key, ReportStrategy nodeConditionHandler) {
        STRATEGY_CONCURRENT_HASH_MAP.put(key, nodeConditionHandler);
    }




}

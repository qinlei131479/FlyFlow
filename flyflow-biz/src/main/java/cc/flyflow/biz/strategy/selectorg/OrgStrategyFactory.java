package cc.flyflow.biz.strategy.selectorg;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class OrgStrategyFactory {

    private static final Map<String, OrgStrategy> COMMON_MAP = new ConcurrentHashMap<>();
    private static final Map<Integer, OrgScopeStrategy> SCOPE_MAP = new ConcurrentHashMap<>();

    /**
     * 提供获取策略的方法
     *
     * @param key
     * @return
     */
    public static OrgStrategy getStrategy(String key) {
        OrgStrategy sendService = COMMON_MAP.get(key);
        return sendService;
    }
    public static OrgScopeStrategy getScopeStrategy(int key) {
        OrgScopeStrategy sendService = SCOPE_MAP.get(key);
        return sendService;
    }

    /**
     * 在Bean属性初始化后执行该方法
     *
     * @param key                  批次类型枚举
     * @param nodeConditionHandler 表达式处理接口
     */
    public static void register(String key, OrgStrategy nodeConditionHandler) {
        COMMON_MAP.put(key, nodeConditionHandler);
    }


    public static void registerScope(Integer key, OrgScopeStrategy nodeConditionHandler) {
        SCOPE_MAP.put(key, nodeConditionHandler);
    }




}

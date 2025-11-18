package cc.flyflow.biz.strategy.assignedtype;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 * @author xiaoge
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ApprovalNodeAssignedTypeStrategyFactory {

    private static final Map<Integer, ApprovalNodeAssignedTypeStrategy> STRATEGY_CONCURRENT_HASH_MAP = new ConcurrentHashMap<>();

    /**
     * 提供获取策略的方法
     *
     * @param key
     * @return
     */
    public static ApprovalNodeAssignedTypeStrategy getStrategy(int key) {
        return  STRATEGY_CONCURRENT_HASH_MAP.get(key);
    }

    /**
     * 在Bean属性初始化后执行该方法
     *
     * @param key                  批次类型枚举
     * @param nodeConditionHandler 表达式处理接口
     */
    public static void register(Integer key, ApprovalNodeAssignedTypeStrategy nodeConditionHandler) {
        STRATEGY_CONCURRENT_HASH_MAP.put(key, nodeConditionHandler);
    }


}

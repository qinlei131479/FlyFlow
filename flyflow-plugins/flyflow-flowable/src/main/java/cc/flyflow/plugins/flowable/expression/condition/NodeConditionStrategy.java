package cc.flyflow.plugins.flowable.expression.condition;

import cc.flyflow.outer.api.dto.flow.Condition;

import java.util.Map;

/**
 * 节点单个条件处理器
 */
public interface NodeConditionStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(String key) {
        NodeExpressionResultStrategyFactory.register(key, this);
    }


    /**
     * 处理数据
     *
     * @param condition
     * @param paramMap
     * @param tenantId
     * @return
     */
    boolean handleResult(Condition condition, Map<String, Object> paramMap, String tenantId);


}

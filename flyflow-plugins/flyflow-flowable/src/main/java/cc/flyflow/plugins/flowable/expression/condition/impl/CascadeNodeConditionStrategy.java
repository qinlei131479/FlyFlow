package cc.flyflow.plugins.flowable.expression.condition.impl;

import cc.flyflow.plugins.flowable.expression.ExpressionHandler;
import cc.flyflow.plugins.flowable.expression.condition.NodeConditionStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.flow.Condition;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.util.EscapeUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 级联类型处理器
 */
@Component
public class CascadeNodeConditionStrategy implements NodeConditionStrategy, InitializingBean {


    /**
     * 处理数据
     *
     * @param condition
     * @param paramMap
     * @param tenantId
     * @return
     */
    @Override
    public boolean handleResult(Condition condition, Map<String, Object> paramMap, String tenantId) {

        String compare = condition.getExpression();
        String id = condition.getKey();
        Object value = condition.getValue();


        ExpressionHandler bean = SpringUtil.getBean(ExpressionHandler.class);
        return bean.cascadeHandler(id, compare, value == null ? null : EscapeUtil.escape(JsonUtil.toJSONString(value)), paramMap.get(id));
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.CASCADE.getValue());
    }
}

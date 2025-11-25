package cc.flyflow.plugins.flowable.expression.condition.impl;

import cc.flyflow.plugins.flowable.expression.ExpressionHandler;
import cc.flyflow.plugins.flowable.expression.condition.NodeConditionStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.flow.Condition;
import cn.hutool.core.convert.Convert;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 字符类型处理器
 */
@Component
public class TextareaNodeConditionStrategy implements NodeConditionStrategy, InitializingBean {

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
        return bean.stringHandler(id, Convert.toStr(value), paramMap.get(id), compare);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.TEXTAREA.getValue());
    }
}

package cc.flyflow.plugins.flowable.expression.condition.impl;

import cc.flyflow.plugins.flowable.expression.ExpressionHandler;
import cc.flyflow.plugins.flowable.expression.condition.NodeConditionStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.flow.Condition;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.EscapeUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Map;

/**
 * 字符类型处理器
 */
@Component
public class SelectUserNodeConditionStrategy implements NodeConditionStrategy, InitializingBean {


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


        ArrayList<Object> list = CollUtil.newArrayList(value);

        ExpressionHandler bean = SpringUtil.getBean(ExpressionHandler.class);


        return bean.userCompare(id,
                EscapeUtil.escape(JsonUtil.toJSONString(list)), compare, paramMap, condition.getUserKey(), tenantId);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.SELECT_USER.getValue());
    }
}

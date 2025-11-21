package cc.flyflow.plugins.flowable.expression.condition.impl;

import cc.flyflow.plugins.flowable.expression.ExpressionHandler;
import cc.flyflow.plugins.flowable.expression.condition.NodeConditionStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.flow.Condition;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 字符类型处理器
 */
@Component
public class TimeRangeNodeConditionStrategy implements NodeConditionStrategy, InitializingBean {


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
        Object value1 = paramMap.get(id);

        List<String> list = StrUtil.isBlankIfStr(value1) ? null : ((List<String>) value1);

        String v = null;
        if (CollUtil.isNotEmpty(list) && list.size() == 2) {
            DateTime d0 = DateUtil.parseDateTime("2000-01-01 " + list.get(0));
            DateTime d1 = DateUtil.parseDateTime("2000-01-01 " + list.get(1));
            long s0 = d0.getTime() / 1000;
            long s1 = d1.getTime() / 1000;
            v = Convert.toStr(s1 - s0);
        }


        ExpressionHandler bean = SpringUtil.getBean(ExpressionHandler.class);

        return bean.numberHandler(id, compare, value, v);

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.TIME_RANGE.getValue());
    }
}

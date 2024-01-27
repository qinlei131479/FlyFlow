package com.cxygzl.core.expression.condition.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.cxygzl.common.constants.FormTypeEnum;
import com.cxygzl.common.dto.flow.Condition;
import com.cxygzl.common.utils.JsonUtil;
import com.cxygzl.core.expression.ExpressionHandler;
import com.cxygzl.core.expression.condition.NodeConditionStrategy;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 明细汇总
 */
@Component
public class LayoutNodeConditionStrategy implements NodeConditionStrategy, InitializingBean {
    /**
     * 抽象方法 处理表达式
     */
    @Override
    public String handleExpression(Condition condition) {


        String compare = condition.getExpression();
        String id = condition.getKey();
        Object value = condition.getValue();

        return StrUtil.format("(expressionHandler.numberHandler(\"{}\",\"{}\",{},execution))", id, compare,
                value);


    }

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

        List<String> split = StrUtil.split(id, "||");
        Object o = paramMap.get(split.get(0));

        List<Map<String,Object>> formParamList= JsonUtil.parseObject(JsonUtil.toJSONString(o),
                new JsonUtil.TypeReference<List<Map<String,Object>>>(){});


        List<BigDecimal> valueList=new ArrayList();

        for (Map<String, Object> map : formParamList) {
            Object o1 = map.get(split.get(1));
            if(o1==null){
                continue;
            }
            valueList.add(Convert.toBigDecimal(o1));
        }
        if(valueList.isEmpty()){
            return bean.layoutHandler(id,compare,value, null);
        }

        BigDecimal reduce = valueList.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return bean.layoutHandler(id,compare,value,reduce );
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.LAYOUT.getType());
    }
}

package cc.flyflow.core.expression.condition;

import cc.flyflow.core.utils.DataUtil;
import cc.flyflow.outer.api.dto.flow.Condition;
import cc.flyflow.outer.api.dto.flow.GroupCondition;
import cc.flyflow.outer.api.dto.flow.MatchCondition;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public class NodeExpressionResultStrategyFactory {

    private static final Map<String, NodeConditionStrategy> STRATEGY_CONCURRENT_HASH_MAP = new ConcurrentHashMap<>();

    /**
     * 提供获取策略的方法
     *
     * @param key
     * @return
     */
    public static NodeConditionStrategy getStrategy(String key) {
        return  STRATEGY_CONCURRENT_HASH_MAP.get(key);
    }

    /**
     * 在Bean属性初始化后执行该方法
     *
     * @param key                  批次类型枚举
     * @param nodeConditionHandler 表达式处理接口
     */
    public static void register(String key, NodeConditionStrategy nodeConditionHandler) {
        STRATEGY_CONCURRENT_HASH_MAP.put(key, nodeConditionHandler);
    }


    /**
     * 表达式结果处理
     *
     * @param condition 表达式对象
     * @param paramMap  所有的参数
     * @param tenantId
     * @return
     */
    public static boolean handleSingleConditionResult(Condition condition, Map<String, Object> paramMap,
                                                      String tenantId) {

        NodeConditionStrategy nodeConditionHandler = getStrategy(condition.getKeyType());

        return nodeConditionHandler.handleResult(condition, paramMap, tenantId);
    }

    /**
     * 组内处理表达式结果
     *
     * @param groupDto
     * @param tenantId
     * @return
     */
    public static boolean handleGroupConditionResult(GroupCondition groupDto, Map<String, Object> paramMap,
                                                     String tenantId) {

        List<Boolean> exps = new ArrayList<>();


        for (Condition condition : groupDto.getConditionList()) {
            boolean b = handleSingleConditionResult(condition, paramMap, tenantId);
            exps.add(b);
        }
        Boolean mode = groupDto.getMode();

        if (!mode.booleanValue()) {
//或
            String join = CollUtil.join(exps, "||");

            return DataUtil.expression("${(" + join + ")}", Dict.create());
        }

        String join = CollUtil.join(exps, "&&");


        return DataUtil.expression("${(" + join + ")}", Dict.create());

    }


    public static boolean handle(MatchCondition matchCondition, Map<String, Object> paramMap, String tenantId) {
        List<Boolean> exps = new ArrayList<>();


        List<GroupCondition> groups = matchCondition.getConditionList();
        if (CollUtil.isEmpty(groups)) {
            return true;
        }
        for (GroupCondition group : groups) {
            boolean s = handleGroupConditionResult(group, paramMap, tenantId);
            exps.add(s);
        }

        if (matchCondition.getGroupRelationMode().booleanValue()) {

            if (!matchCondition.getMode().booleanValue()) {
                String join = CollUtil.join(exps, "||");


                return DataUtil.expression("${(" + join + ")}", Dict.create());
            }

            String join = CollUtil.join(exps, "&&");

            return DataUtil.expression("${(" + join + ")}", Dict.create());

        }
        List<Map<Object, Object>> mapList = matchCondition.getGroupRelation();


        StringBuilder expStr = new StringBuilder();
        for (Map<Object, Object> map : mapList) {
            String str = MapUtil.getStr(map, "exp");

            expStr.append(str);

        }


        String expStrString = expStr.toString();

        int index = 0;
        for (boolean exp : exps) {
            expStrString = CharSequenceUtil.replace(expStrString, "c" + (index + 1), Convert.toStr(exp));

            index++;

        }

        return DataUtil.expression("${(" + expStrString + ")}", Dict.create());


    }


}

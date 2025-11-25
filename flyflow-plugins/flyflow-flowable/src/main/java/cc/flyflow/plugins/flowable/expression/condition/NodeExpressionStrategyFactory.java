package cc.flyflow.plugins.flowable.expression.condition;

import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.inner.api.convert.MatchConditionConvert;
import cc.flyflow.inner.api.dto.node.EmptyNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.outer.api.dto.flow.Condition;
import cc.flyflow.outer.api.dto.flow.GroupCondition;
import cc.flyflow.outer.api.dto.flow.MatchCondition;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
public class NodeExpressionStrategyFactory {


    /**
     * 返回表达式
     *
     * @param nodeConditionDto
     * @return
     */
    public static String handleSingleConditionExpression(Condition nodeConditionDto) {
        String s = IdUtil.fastSimpleUUID();
        ParamDataStoreFactory.getInstance().saveAll(s, s, nodeConditionDto, null);

        return CharSequenceUtil.format("(expressionHandler.handle(execution,\"{}\"))", s);

    }


    /**
     * 组内处理表达式
     *
     * @param groupDto
     * @return
     */
    public static String handleGroupConditionExpression(GroupCondition groupDto) {

        List<String> exps = new ArrayList<>();


        for (Condition condition : groupDto.getConditionList()) {
            String singleExpression = handleSingleConditionExpression(condition);
            exps.add(singleExpression);
        }
        Boolean mode = groupDto.getMode();

        if (!mode) {
            String join = CollUtil.join(exps, "||");

            return "(" + join + ")";
        }

        String join = CollUtil.join(exps, "&&");
        return "(" + join + ")";
    }


    /**
     * 处理单个分支表达式
     *
     * @return
     */
    public static String handle(MatchCondition node) {


        Boolean checkFrom = node.getCheckFrom();
        if (checkFrom) {
            //远程的处理
            String s = IdUtil.fastSimpleUUID();
            ParamDataStoreFactory.getInstance().saveAll(s, s, node, null);
            return CharSequenceUtil.format("${expressionHandler.httpHandler(execution,\"{}\")}", s);
        }


        List<String> exps = new ArrayList<>();


        List<GroupCondition> groups = node.getConditionList();
        if (CollUtil.isEmpty(groups)) {
            return "${1==1}";
        }
        for (GroupCondition group : groups) {
            String s = handleGroupConditionExpression(group);
            exps.add(s);
        }

        if (node.getGroupRelationMode()) {

            if (!node.getMode()) {
                String join = CollUtil.join(exps, "||");
                return "${(" + join + ")}";
            }

            String join = CollUtil.join(exps, "&&");
            return "${(" + join + ")}";
        }
        List<Map<Object, Object>> mapList = node.getGroupRelation();


        StringBuilder expStr = new StringBuilder();
        for (Map<Object, Object> map : mapList) {
            String str = MapUtil.getStr(map, "exp");

            expStr.append(str);

        }


        String expStrString = expStr.toString();

        int index = 0;
        for (String exp : exps) {
            expStrString = CharSequenceUtil.replace(expStrString, "c" + (index + 1), exp);

            index++;

        }

        return "${(" + expStrString + ")}";


    }

    /**
     * 处理分支表达式分支表达式
     *
     * @param branchs      所有分支
     * @param currentIndex
     * @return
     */
    public static String handleDefaultBranch(List<Node> branchs, int currentIndex) {

        List<String> expList = new ArrayList<>();


        int index = 1;
        for (Node branch : branchs) {

            if (index == currentIndex + 1) {
                break;
            }

            EmptyNode emptyNode = (EmptyNode) branch;

            String exp = handle(SpringUtil.getBean(MatchConditionConvert.class).toFromEmptyNode(emptyNode));
            String s = CharSequenceUtil.subBetween(exp, "${", "}");
            expList.add(CharSequenceUtil.format("({})", s));

            index++;
        }


        String finalExp = (currentIndex + 1 == branchs.size()) ? "1==1" : CharSequenceUtil.subBetween(handle(SpringUtil.getBean(MatchConditionConvert.class).toFromEmptyNode((EmptyNode) branchs.get(currentIndex))), "${", "}");

        String exp = CharSequenceUtil.format("${!({})&&({})}", CollUtil.join(expList, "||"), finalExp);
        log.info(" 参数索引：{}  表达式：{}", currentIndex, exp);
        return exp;
    }

}

package cc.flyflow.plugins.flowable.expression;

import cc.flyflow.plugins.flowable.expression.condition.NodeExpressionResultStrategyFactory;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.DataUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.EmptyNode;
import cc.flyflow.inner.api.dto.node.SubProcessNode;
import cc.flyflow.inner.api.dto.node.config.FormMappingData;
import cc.flyflow.inner.api.utils.AreaUtil;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.constants.*;
import cc.flyflow.outer.api.dto.flow.Condition;
import cc.flyflow.outer.api.dto.form.AreaFormValue;
import cc.flyflow.outer.api.dto.form.CascadeFormValue;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.form.SelectValue;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.dto.third.UserFieldDto;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.EscapeUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.*;

/**
 * 表达式解析
 * @author: xiaoge
 */
@Component("expressionHandler")
@Slf4j
public class ExpressionHandler {


    /**
     * 日期时间比较
     *
     * @param key
     * @param symbol
     * @param param
     * @param execution
     * @param format    时间格式化模式
     * @return
     */
    public boolean dateTimeHandler(String key, String symbol, Object param, DelegateExecution execution, String format) {


        return dateTimeHandler(key, symbol, param, execution.getVariable(key), format);

    }

    public boolean dateTimeHandler(String key, String symbol, Object param, Object value, String format) {


        log.debug("表单值：key={} value={}", key, JsonUtil.toJSONString(value));
        log.debug("条件 标识:{} 参数：{} 格式：{}", symbol, JsonUtil.toJSONString(param), format);

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.EMPTY)) {

            return value == null || StrUtil.isBlankIfStr(value);

        }
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_EMPTY)) {

            return value != null && !StrUtil.isBlankIfStr(value);

        }
        //表单值为空
        if (value == null) {
            return false;
        }

        long valueTime = DateUtil.parse(value.toString(), format).getTime();
        long paramTime = DateUtil.parse(param.toString(), format).getTime();


        return compare(CharSequenceUtil.format("${key{}{}}", symbol, paramTime), Dict.create().set("key", valueTime));
    }

    /**
     * 地区处理
     *
     * @param key
     * @param symbol
     * @param param
     * @param execution
     * @return
     */
    public boolean areaHandler(String key, String symbol, Object param, DelegateExecution execution) {

        return areaHandler(key, symbol, param, execution.getVariable(key));


    }

    /**
     * 级联处理
     *
     * @param key
     * @param symbol
     * @param param
     * @param execution
     * @return
     */
    public boolean cascadeHandler(String key, String symbol, Object param, DelegateExecution execution) {

        return cascadeHandler(key, symbol, param, execution.getVariable(key));


    }

    public boolean areaHandler(String key, String symbol, Object param, Object value) {


        log.debug("表单值：key={} value={}", key, JsonUtil.toJSONString(value));
        log.debug("条件 标识:{} 参数：{}", symbol, JsonUtil.toJSONString(param));
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.EMPTY)) {

            return value == null || StrUtil.isBlankIfStr(value) || Convert.toMap(Object.class, Object.class, value).isEmpty();

        }
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_EMPTY)) {

            return value != null && !StrUtil.isBlankIfStr(value) && !Convert.toMap(Object.class, Object.class, value).isEmpty();

        }
        String unescape = EscapeUtil.unescape(param.toString());


        //表单值为空
        if (value == null || Convert.toMap(Object.class, Object.class, value).isEmpty()) {
            return false;
        }
        AreaFormValue areaFormValueParam = JsonUtil.parseObject(unescape, AreaFormValue.class);
        String paramCode = areaFormValueParam.getCode();

        AreaFormValue areaFormValueValue = BeanUtil.copyProperties(value, AreaFormValue.class);
        String valueCode = areaFormValueValue.getCode();

        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.EQUAL, symbol)) {
            return CharSequenceUtil.equals(paramCode, valueCode);
        }

        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.NOT_EQUAL, symbol)) {
            return !CharSequenceUtil.equals(paramCode, valueCode);
        }


        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.IN, symbol)) {
            return AreaUtil.contain(paramCode, valueCode);
        }


        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.NOT_IN, symbol)) {
            return !AreaUtil.contain(paramCode, valueCode);

        }

        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.CONTAIN, symbol)) {
            return AreaUtil.contain(valueCode, paramCode);

        }


        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.NOT_CONTAIN, symbol)) {
            return !AreaUtil.contain(valueCode, paramCode);

        }


        return false;

    }

    public boolean cascadeHandler(String key, String symbol, Object param, Object value) {


        log.debug("表单值：key={} value={}", key, JsonUtil.toJSONString(value));
        log.debug("条件 标识:{} 参数：{}", symbol, JsonUtil.toJSONString(param));
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.EMPTY)) {

            return value == null || StrUtil.isBlankIfStr(value) || Convert.toMap(Object.class, Object.class, value).isEmpty();

        }
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_EMPTY)) {

            return value != null && !StrUtil.isBlankIfStr(value) && !Convert.toMap(Object.class, Object.class, value).isEmpty();

        }


        //表单值为空
        if (value == null || Convert.toMap(Object.class, Object.class, value).isEmpty()) {
            return false;
        }
        String unescape = EscapeUtil.unescape(param.toString());

        CascadeFormValue areaFormValueParam = JsonUtil.parseObject(unescape, CascadeFormValue.class);
        String paramCode = areaFormValueParam.getKey();

        CascadeFormValue areaFormValueValue = BeanUtil.copyProperties(value, CascadeFormValue.class);
        String valueCode = areaFormValueValue.getKey();

        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.EQUAL, symbol)) {
            return CharSequenceUtil.equals(paramCode, valueCode);
        }

        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.NOT_EQUAL, symbol)) {
            return !CharSequenceUtil.equals(paramCode, valueCode);
        }


        return false;

    }

    /**
     * 数字类型比较
     *
     * @param key       表单key
     * @param symbol    比较符号
     * @param param     表单参数
     * @param execution
     * @return
     */
    public boolean numberHandler(String key, String symbol, Object param, DelegateExecution execution) {

        return numberHandler(key, symbol, param, execution.getVariable(key));


    }


    public boolean numberHandler(String key, String symbol, Object param, Object value) {


        log.debug("表单值：key={} value={}", key, JsonUtil.toJSONString(value));
        log.debug("条件 标识:{} 参数：{}", symbol, JsonUtil.toJSONString(param));

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.EMPTY)) {

            return value == null || StrUtil.isBlankIfStr(value);

        }
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_EMPTY)) {

            return value != null && !StrUtil.isBlankIfStr(value);

        }

        //表单值为空
        if (value == null) {
            return false;
        }


        return compare(CharSequenceUtil.format("${key{}{}}", symbol, param), Dict.create().set("key", Convert.toNumber(value)));

    }


    private Boolean compare(String symbol, Dict value) {
        return DataUtil.expression(symbol, value);
    }


    /**
     * 判断字符数组包含
     *
     * @param key 表单key
     * @return
     */
    public boolean selectHandler(String key, DelegateExecution execution, String param, String symbol) {
        return selectHandler(key, execution.getVariables(), param, symbol);
    }

    public boolean selectHandler(String key, Map<String, Object> execution, String param, String symbol) {
        List<SelectValue> paramObjList = JsonUtil.parseArray(EscapeUtil.unescape(param), SelectValue.class);
        List<String> paramList = paramObjList == null ? new ArrayList<>() :
                paramObjList.stream().map(SelectValue::getKey).collect(Collectors.toList());
        Object value = execution.get(key);


        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.EMPTY)) {

            return value == null || StrUtil.isBlankIfStr(value) || JsonUtil.toList(value).size() == 0;

        }
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_EMPTY)) {

            return value != null && !StrUtil.isBlankIfStr(value) && JsonUtil.toList(value).size() > 0;

        }

        if (value == null) {
            return false;
        }
        List<SelectValue> list = JsonUtil.toList(SelectValue.class, value);
        return selectHandler(list.stream().map(SelectValue::getKey).collect(Collectors.toList()), paramList, symbol);
    }

    public boolean selectHandler(Object value, List<String> paramList, String symbol) {


        log.debug("表单值：value={}  symbol={}", JsonUtil.toJSONString(value), symbol);
        log.debug("条件  参数：{}", JsonUtil.toJSONString(paramList));

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.EMPTY)) {

            return value == null || StrUtil.isBlankIfStr(value) || JsonUtil.toList(value).size() == 0;

        }
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_EMPTY)) {

            return value != null && !StrUtil.isBlankIfStr(value) && JsonUtil.toList(value).size() > 0;

        }

        if (value == null || JsonUtil.toList(value).size() == 0) {
            return false;
        }

        List<String> valueList = JsonUtil.toList(String.class, value);

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.EQUAL)) {
            //等于
            if (valueList.size() != paramList.size()) {
                return false;
            }
            paramList.removeAll(valueList);
            return paramList.isEmpty();


        }

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_EQUAL)) {
            //不等于
            if (valueList.size() != paramList.size()) {
                return true;
            }
            paramList.removeAll(valueList);
            return !paramList.isEmpty();
        }

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.IN)) {
            //属于
            if (valueList.size() > paramList.size()) {
                return false;
            }


            valueList.removeAll(paramList);

            return valueList.isEmpty();
        }

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_IN)) {
            //不属于

            int size = valueList.size();

            valueList.removeAll(paramList);

            return !valueList.isEmpty();
        }

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.CONTAIN)) {
            //包含

            paramList.removeAll(valueList);

            return paramList.isEmpty();
        }


        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_CONTAIN)) {
            //不包含
            int size = paramList.size();
            paramList.removeAll(valueList);

            return paramList.size() == size;
        }
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.INTERSECTION)) {
            int size = paramList.size();
            paramList.removeAll(valueList);
            return paramList.size() < size;
        }
        return false;
    }

    /**
     * 处理表达式
     *
     * @param execution
     * @param uniqueId
     * @return
     */
    public boolean handle(DelegateExecution execution, String uniqueId) {
        String s = ParamDataStoreFactory.getInstance().get(uniqueId, uniqueId, execution.getTenantId());
        Condition condition = JsonUtil.parseObject(s, Condition.class);
        Map<String, Object> variables = execution.getVariables();
        return NodeExpressionResultStrategyFactory.handleSingleConditionResult(condition, variables, execution.getTenantId());
    }

    /**
     * 字符串判断
     *
     * @param key   表单key
     * @param param 参数
     * @return
     */
    public boolean stringHandler(String key, String param, DelegateExecution execution, String symbol) {

        return stringHandler(key, param, execution.getVariable(key), symbol);

    }

    /**
     * 判断所有的变量是否为null
     *
     * @param execution
     * @param keyArr
     * @return
     */
    public boolean isAllNull(DelegateExecution execution, String... keyArr) {
        Map<String, Object> variables = execution.getVariables(ListUtil.of(keyArr));
        for (String s : keyArr) {
            Object o = variables.get(s);
            if (o != null) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断所有的变量是否为false
     *
     * @param execution
     * @param keyArr
     * @return
     */
    public boolean isAllFalse(DelegateExecution execution, String... keyArr) {
        Map<String, Object> variables = execution.getVariables(ListUtil.of(keyArr));
        for (String s : keyArr) {

            Boolean bool = MapUtil.getBool(variables, s);
            if (bool == null) {
                return false;
            }

            if (bool) {
                return false;
            }
        }
        return true;
    }

    /**
     * 不是所有的都是true
     *
     * @param execution
     * @param keyArr
     * @return
     */
    public boolean isNotAllTrue(DelegateExecution execution, String... keyArr) {
        Map<String, Object> variables = execution.getVariables(ListUtil.of(keyArr));
        for (String s : keyArr) {

            Boolean bool = MapUtil.getBool(variables, s);
            if (bool == null) {
                return true;
            }

            if (!bool) {
                return true;
            }
        }
        return false;
    }

    /**
     * 没有一个是true
     *
     * @param execution
     * @param keyArr
     * @return
     */
    public boolean isAllNotTrue(DelegateExecution execution, String... keyArr) {
        Map<String, Object> variables = execution.getVariables(ListUtil.of(keyArr));
        for (String s : keyArr) {

            Boolean bool = MapUtil.getBool(variables, s);
            if (bool == null) {
                continue;
            }

            if (bool) {
                return false;
            }
        }
        return true;
    }

    /**
     * 是否跳过发起人节点
     *
     * @param execution
     * @return
     */
    public boolean skipRootNode(DelegateExecution execution) {

        Map<String, Object> variables = execution.getVariables(CollUtil.newArrayList(SUB_PROCESS_STARTER_NODE,
                REJECT_TO_STARTER_NODE, SUB_PROCESS_AUTO_SKIP_ROOT_NODE, IS_ASYNC_SUB_PROCESS));

        log.info("是否跳过发起人节点参数：{}  {}", execution.getProcessInstanceId(), JsonUtil.toJSONString(variables));

        //是否驳回的
        Boolean reject = MapUtil.getBool(variables, REJECT_TO_STARTER_NODE, false);
        if (reject) {
            //不跳过
            return false;
        }

        //是否是异步子流程
        Boolean isAsyncSubProcess = MapUtil.getBool(variables, IS_ASYNC_SUB_PROCESS, false);

        //是否是子流程节点
        Boolean subnode = MapUtil.getBool(variables, SUB_PROCESS_STARTER_NODE, false);
        if (!subnode && !isAsyncSubProcess) {
            //非子流程也不是异步子流程
            return true;
        }

        return MapUtil.getBool(variables, SUB_PROCESS_AUTO_SKIP_ROOT_NODE, false);
    }


    public boolean stringHandler(String key, String param, Object value, String symbol) {

        log.debug("表单值：key={} value={}", key, JsonUtil.toJSONString(value));
        log.debug("条件  参数：{}", JsonUtil.toJSONString(param));

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.EMPTY)) {

            return value == null || StrUtil.isBlankIfStr(value);

        }
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_EMPTY)) {

            return value != null && !StrUtil.isBlankIfStr(value);

        }
        if (value == null) {
            return false;
        }

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.EQUAL)) {

            return CharSequenceUtil.equals(value.toString(), param);

        }

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_EQUAL)) {

            return !CharSequenceUtil.equals(value.toString(), param);

        }


        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.CONTAIN)) {

            return CharSequenceUtil.contains(value.toString(), param);

        }

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_CONTAIN)) {

            return !CharSequenceUtil.contains(value.toString(), param);

        }


        return false;
    }


    public boolean deptCompare(String key, String param, String symbol, DelegateExecution execution) {
        Map<String, Object> variables = execution.getVariables();
        return deptCompare(param, symbol, variables.get(key), execution.getTenantId());
    }

    public boolean deptCompare(String param, String symbol, Object value, String tenantId) {
        param = EscapeUtil.unescape(param);


        String jsonString = JsonUtil.toJSONString(value);
        log.debug("表单值：  value={} symbol={}", jsonString, symbol);
        log.debug("条件  参数：{}", param);

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.EMPTY)) {

            return value == null || StrUtil.isBlankIfStr(value) || JsonUtil.toList(value).size() == 0;

        }
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_EMPTY)) {

            return value != null && !StrUtil.isBlankIfStr(value) && JsonUtil.toList(value).size() > 0;

        }

        if (value == null || JsonUtil.toList(value).size() == 0) {
            return false;
        }

        //表单值
        List<NodeUser> nodeUserDtoList = JsonUtil.parseArray(jsonString, NodeUser.class);
        if (CollUtil.isEmpty(nodeUserDtoList) || nodeUserDtoList.size() != 1) {
            return false;
        }
        // NodeUser nodeUserDto = nodeUserDtoList.get(0);

        //参数
        List<NodeUser> paramDeptList = JsonUtil.parseArray(param, NodeUser.class);
        List<String> deptIdList = paramDeptList.stream().map(NodeUser::getId).collect(Collectors.toList());

//        String deptId = nodeUserDto.getId();
        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.IN_CHILD)) {
            //属于同级及子级

            Set<String> queryDeptIdList = new HashSet<>();

            for (NodeUser nodeUser : nodeUserDtoList) {
                String deptId = nodeUser.getId();
                //查询所有的上级部门
                List<DeptDto> deptDtoList = BizHttpUtil.queryParentDeptList(deptId, tenantId).getData();
                List<String> collect = deptDtoList.stream().map(DeptDto::getId).collect(Collectors.toList());
                queryDeptIdList.addAll(collect);
            }
            int oldSize = deptIdList.size();
            deptIdList.removeAll(queryDeptIdList);
            return deptIdList.size() < oldSize;

        }

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_IN_CHILD)) {
            //notin_child

            Set<String> queryDeptIdList = new HashSet<>();

            for (NodeUser nodeUser : nodeUserDtoList) {
                String deptId = nodeUser.getId();
                List<DeptDto> deptDtoList = BizHttpUtil.queryParentDeptList(deptId, tenantId).getData();
                List<String> collect = deptDtoList.stream().map(DeptDto::getId).collect(Collectors.toList());

                queryDeptIdList.addAll(collect);
            }


            int oldSize = deptIdList.size();
            deptIdList.removeAll(queryDeptIdList);
            return deptIdList.size() >= oldSize;

        }

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.IN)) {
            //属于

            List<String> collect = nodeUserDtoList.stream().map(NodeUser::getId).collect(Collectors.toList());

            return !CollUtil.intersection(collect, deptIdList).isEmpty();

        }

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_IN)) {
            //不属于
            List<String> collect = nodeUserDtoList.stream().map(NodeUser::getId).collect(Collectors.toList());

            return CollUtil.intersection(collect, deptIdList).isEmpty();


        }


        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.CONTAIN)) {
            //包含同级及子级
            Set<String> queryDeptIdSet = new HashSet<>();

            List<String> queryChildrenDeptIdList = nodeUserDtoList.stream().map(NodeUser::getId).collect(Collectors.toList());
            Map<String, List<DeptDto>> childrenDeptMap = BizHttpUtil.batchQueryChildDeptList(queryChildrenDeptIdList, tenantId).getData();
            for (Map.Entry<String, List<DeptDto>> entry : childrenDeptMap.entrySet()) {
                Set<String> collect = entry.getValue().stream().map(DeptDto::getId).collect(Collectors.toSet());
                queryDeptIdSet.addAll(collect);
            }


            deptIdList.removeAll(queryDeptIdSet);
            return deptIdList.isEmpty();
        }

        if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_CONTAIN)) {
            //不包含
            Set<String> queryDeptIdSet = new HashSet<>();


            List<String> queryChildrenDeptIdList = nodeUserDtoList.stream().map(w -> w.getId()).collect(Collectors.toList());
            Map<String, List<DeptDto>> childrenDeptMap = BizHttpUtil.batchQueryChildDeptList(queryChildrenDeptIdList, tenantId).getData();
            for (Map.Entry<String, List<DeptDto>> entry : childrenDeptMap.entrySet()) {
                Set<String> collect = entry.getValue().stream().map(DeptDto::getId).collect(Collectors.toSet());
                queryDeptIdSet.addAll(collect);
            }


            int size = deptIdList.size();
            deptIdList.removeAll(queryDeptIdSet);
            return deptIdList.size() == size;
        }


        return false;

    }


    /**
     * user判断
     *
     * @param key     表单key
     * @param param1  参数
     * @param userKey 比如年龄age
     * @return
     */
    public boolean userCompare(String key, String param1, String symbol, DelegateExecution execution, String userKey) {
        return userCompare(key, param1, symbol, execution.getVariables(), userKey, execution.getTenantId());
    }

    public boolean userCompare(String key, String param1, String symbol, Map<String, Object> execution,
                               String userKey, String tenantId) {

        param1 = EscapeUtil.unescape(param1);
        Object o = JsonUtil.parseArray(param1, Object.class).get(0);


        Object value = execution.get(key);

        String jsonString = JsonUtil.toJSONString(value);
        log.debug("表单值：key={} value={}   symbol={} userKey={} ", key, jsonString, symbol, userKey);
        log.debug("条件  参数：{}", o);


        if (CharSequenceUtil.equals(userKey, FlyFlowConstant.ConditionSymbol.EMPTY)) {

            return value == null || StrUtil.isBlankIfStr(value) || JsonUtil.toList(value).size() == 0;

        }
        if (CharSequenceUtil.equals(userKey, FlyFlowConstant.ConditionSymbol.NOT_EMPTY)) {

            return value != null && !StrUtil.isBlankIfStr(value) && JsonUtil.toList(value).size() > 0;

        }

        if (value == null || JsonUtil.toList(value).size() == 0) {
            return false;
        }
        if (value == null) {
            return false;
        }

        //表单值
        List<NodeUser> nodeUserDtoList = JsonUtil.parseArray(jsonString, NodeUser.class);
        if (CollUtil.isEmpty(nodeUserDtoList) || nodeUserDtoList.size() != 1) {
            return false;
        }
        NodeUser nodeUserDto = nodeUserDtoList.get(0);
        //获取用户值


        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.RANGE_USER, userKey)) {
            //参数
            List<NodeUser> paramDeptList = JsonUtil.parseArray(JsonUtil.toJSONString(o), NodeUser.class);

            List<String> userIdList = paramDeptList.stream().filter(w -> CharSequenceUtil.equals(w.getType(),
                    NodeUserTypeEnum.USER.getValue())).map(w -> (w.getId())).collect(Collectors.toList());


            if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.IN)) {
                //属于

                if (userIdList.contains(nodeUserDto.getId())) {
                    return true;
                }


                return false;
            }


            if (CharSequenceUtil.equals(symbol, FlyFlowConstant.ConditionSymbol.NOT_IN)) {
                //不属于

                if (userIdList.contains(nodeUserDto.getId())) {
                    return false;
                }

                return true;
            }

            return false;
        }
        //获取用户值


        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.RANGE_DEPT, userKey)) {
            //参数
            List<NodeUser> nodeUserList = new ArrayList<>();

            if (STARTER_USER.equals(key)) {
                //发起人
                String mainDeptId = MapUtil.getStr(execution, START_USER_MAIN_DEPTID_KEY);
                if (CharSequenceUtil.isBlank(mainDeptId)) {
                    throw new BusinessException("未获取到发起人的部门id");
                }
                {
                    NodeUser n = new NodeUser();
                    //获取流程中的发起人的部门id
                    n.setId(mainDeptId);
                    n.setType(NodeUserTypeEnum.DEPT.getValue());
                    nodeUserList.add(n);
                }

            } else {

                UserDto userDto = BizHttpUtil.queryUserInfo(nodeUserDto.getId(), tenantId);

                List<String> deptIdList = userDto.getDeptIdList();

                for (String s : deptIdList) {
                    NodeUser n = new NodeUser();
                    n.setId(s);
                    n.setType(NodeUserTypeEnum.DEPT.getValue());
                    nodeUserList.add(n);
                }


            }


            return deptCompare(JsonUtil.toJSONString(o), symbol, nodeUserList, tenantId);

        }
        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.ROLE, userKey)) {
            // 角色

            //参数
            List<NodeUser> paramList = JsonUtil.parseArray(JsonUtil.toJSONString(o), NodeUser.class);
            if (paramList == null) {
                paramList = new ArrayList<>();
            }
            //当前用户
            String userId = nodeUserDto.getId();

            List<String> roleIdList = BizHttpUtil.loadRoleIdListByUserId(userId, tenantId);

            return selectHandler(roleIdList, paramList.stream().map(NodeUser::getId).collect(Collectors.toList()), symbol);

        }
        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.POST, userKey)) {
            // 岗位

            //参数
            List<NodeUser> paramList = JsonUtil.parseArray(JsonUtil.toJSONString(o), NodeUser.class);
            if (paramList == null) {
                paramList = new ArrayList<>();
            }
            //当前用户
            String userId = nodeUserDto.getId();

            List<String> postIdList = BizHttpUtil.loadPostIdListByUserId(userId, tenantId);

            return selectHandler(postIdList, paramList.stream().map(NodeUser::getId).collect(Collectors.toList()), symbol);
        }
        if (CharSequenceUtil.equals(FlyFlowConstant.ConditionSymbol.IS_DEPT_LEADER, userKey)) {
            // 是否是部门主管

            //参数

            Boolean isDeptLeader = Convert.toBool(o, false);

            //当前用户
            String userId = nodeUserDto.getId();

            List<String> deptIdList = BizHttpUtil.loadDeptIdOfLeaderListByUserId(userId, tenantId);

            if(isDeptLeader){
                return CollUtil.isNotEmpty(deptIdList);
            }
            return CollUtil.isEmpty(deptIdList);

        }
        Map<String, Object> userInfo = BizHttpUtil.queryUserAllInfo(nodeUserDto.getId(), tenantId).getData();
        log.debug("查询到的用户信息:{}", JsonUtil.toJSONString(userInfo));
        //查询变量属性
        List<UserFieldDto> userFieldDtoList = BizHttpUtil.queryUseField(tenantId).getData();
        UserFieldDto userFieldDto = userFieldDtoList.stream().filter(w -> CharSequenceUtil.equals(w.getKey(), userKey)).findFirst().get();
        Object userValue = userInfo.get(userKey);
        if (CharSequenceUtil.equalsAny(userFieldDto.getType(), FormTypeEnum.INPUT.getValue(), FormTypeEnum.TEXTAREA.getValue())) {
            return stringHandler(userKey, Convert.toStr(o), userValue, symbol);
        }
        if (CharSequenceUtil.equals(userFieldDto.getType(), FormTypeEnum.NUMBER.getValue())) {
            return numberHandler(userKey, symbol, Convert.toStr(o), userValue);
        }
        if (CharSequenceUtil.equals(userFieldDto.getType(), FormTypeEnum.FORMULA.getValue())) {
            return numberHandler(userKey, symbol, Convert.toStr(o), userValue);
        }
//        if (CharSequenceUtil.equals(userFieldDto.getType(), FormTypeEnum.DATE_RANGE.getValue())) {
//            List<String> list = JsonUtil.parseArray(JsonUtil.toJSONString(o), String.class);
//            String v = null;
//            if (CollUtil.isNotEmpty(list) && list.size() == 2) {
//                DateTime d0 = DateUtil.parseDate(list.get(0));
//                DateTime d1 = DateUtil.parseDate(list.get(1));
//                int s0 = DateUtil.second(d0);
//                int s1 = DateUtil.second(d1);
//                v = Convert.toStr(s1-s0);
//            }
//
//            return numberHandler(userKey, symbol, v, userValue);
//        }

        if (CharSequenceUtil.equals(userFieldDto.getType(), FormTypeEnum.DATE.getValue())) {
            return dateTimeHandler(userKey, symbol, Convert.toStr(o), userValue, "yyyy-MM-dd");
        }


        if (CharSequenceUtil.equals(userFieldDto.getType(), FormTypeEnum.DATE_TIME.getValue())) {
            return dateTimeHandler(userKey, symbol, Convert.toStr(o), userValue, "yyyy-MM-dd HH:mm:ss");
        }


        if (CharSequenceUtil.equals(userFieldDto.getType(), FormTypeEnum.TIME.getValue())) {
            return dateTimeHandler(userKey, symbol, Convert.toStr(o), userValue, "HH-mm-ss");
        }

        //单选
        if (CharSequenceUtil.equalsAny(userFieldDto.getType(), FormTypeEnum.SINGLE_SELECT.getValue())) {
            List<SelectValue> selectValueList = BeanUtil.copyToList(JsonUtil.toList(o), SelectValue.class);

            return selectHandler((userValue == null || StrUtil.isBlankIfStr(userValue)) ? new ArrayList<>() :
                            (CollUtil.newArrayList(userValue)),
                    CollUtil.isEmpty(selectValueList) ? null :
                            selectValueList.stream().map(SelectValue::getKey).collect(Collectors.toList()), symbol);
        }

        //多选
        if (CharSequenceUtil.equalsAny(userFieldDto.getType(),
                FormTypeEnum.MULTI_SELECT.getValue())) {
            List<SelectValue> selectValueList = BeanUtil.copyToList(JsonUtil.toList(o), SelectValue.class);

            return selectHandler((userValue == null || StrUtil.isBlankIfStr(userValue)) ? new ArrayList<>() :
                            (JsonUtil.parseOriArray(Convert.toStr(userValue))),
                    CollUtil.isEmpty(selectValueList) ? null :
                            selectValueList.stream().map(SelectValue::getKey).collect(Collectors.toList()), symbol);
        }


        return false;

    }

    /**
     * http表达式
     *
     * @param s
     * @return
     */
    public boolean httpHandler(DelegateExecution execution, String s) {

        String tenantId = execution.getTenantId();
        EmptyNode node = (EmptyNode) ParamDataStoreFactory.getInstance().getNode(s, s, tenantId);
        log.info("http表达式解析之后的数据:{}", JsonUtil.toJSONString(node));

        Map<String, Object> variables = execution.getVariables();
        String currentActivityId = execution.getCurrentActivityId();
        String mainNodeId = FlowableUtils.getNodeIdFromExtension(execution.getProcessInstanceId(), currentActivityId);
        String result = HttpUtil.flowExtensionHttpRequest(
                new HttpUtil.ExtensionHttpRequestParams(node.getRemote(), variables, FlowableUtils.getFlowId(execution.getProcessDefinitionId(), tenantId),
                        execution.getTenantId(), null, null, tenantId,
                        mainNodeId, MapUtil.getInt(variables, FlyFlowConstant.VariableKey.NODE_TYPE), null, null, null));


        return Convert.toBool(result, false);

    }

    /**
     * 调用活动 处理变量输入
     *
     * @param key
     * @param execution
     * @return
     */
    public Object callActivityVariables(String key, DelegateExecution execution, int flag) {
        return callActivityVariables(key, execution, flag, null);
    }

    /**
     * 调用活动 处理变量输入
     *
     * @param key
     * @param execution
     * @return
     */
    public Object callActivityVariables(String key, DelegateExecution execution, int flag,
                                        String param1) {
        String mainNodeId = FlowableUtils.getNodeIdFromExtension(execution.getProcessInstanceId(), execution.getCurrentActivityId());

        if (flag == 8) {
            //主流程向子流程传递节点id
            return param1;
        }
        if (flag == 1) {
            //处理发起人
            Object variable = execution.getVariable(key);
            return CollUtil.newArrayList(variable);

        }

        if (flag == 22) {
            //多实例
            //处理发起人部门
            Object variable = execution.getVariable(key);
            NodeUser nodeUser = BeanUtil.toBean(variable, NodeUser.class, CopyOptions.create());
            String deptId = nodeUser.getDeptId();
            if (CharSequenceUtil.isNotBlank(deptId)) {
                return deptId;
            }
            UserDto userDto = BizHttpUtil.queryUserInfo(nodeUser.getId(), execution.getTenantId());

            return userDto.getDeptIdList().get(0);

        }

        if (flag == 2) {
            //当子流程发起人是来自表单时，处理为空的场景
            Object variable = execution.getVariable(key);
            if (variable == null || CollUtil.isEmpty((List) variable)) {

                String processDefinitionId = execution.getProcessDefinitionId();
                String flowId = FlowableUtils.getFlowId(processDefinitionId, execution.getTenantId());



                //发起人为空
                SubProcessNode subProcessNode = (SubProcessNode) ParamDataStoreFactory.getInstance().getNode(flowId,
                        mainNodeId,
                        execution.getTenantId());

                Integer starterModeEmptyMode = subProcessNode.getStarterModeEmptyMode();
                if (starterModeEmptyMode == FlyFlowConstant.SubProcessStarterEmptyMode.SAME_AS_MAIN_STARTER) {
                    //同主流程发起人
                    return execution.getVariable(STARTER_USER);
                }
                if (starterModeEmptyMode == FlyFlowConstant.SubProcessStarterEmptyMode.SAME_AS_SUB_ADMIN) {
                    //子流程管理员
                    String adminId = BizHttpUtil.queryProcessAdmin(param1, execution.getTenantId()).getData();

                    Map<String, Object> data = BizHttpUtil.queryUserAllInfo(adminId, execution.getTenantId()).getData();

                    NodeUser nodeUser = BeanUtil.toBean(data, NodeUser.class, CopyOptions.create());
                    nodeUser.setType(NodeUserTypeEnum.USER.getValue());
                    return CollUtil.newArrayList(nodeUser);
                }
                if (starterModeEmptyMode == FlyFlowConstant.SubProcessStarterEmptyMode.SAME_AS_MAIN_ADMIN) {
                    //主流程管理员
                    String adminId = BizHttpUtil.queryProcessAdmin(flowId, execution.getTenantId()).getData();

                    Map<String, Object> data = BizHttpUtil.queryUserAllInfo(adminId, execution.getTenantId()).getData();

                    NodeUser nodeUser = BeanUtil.toBean(data, NodeUser.class, CopyOptions.create());
                    nodeUser.setType(NodeUserTypeEnum.USER.getValue());
                    return CollUtil.newArrayList(nodeUser);
                }

            }
            return variable;

        }
        if (flag == 21) {
            //发起人是来自表单 处理发起人的部门
            //当子流程发起人是来自表单时，处理为空的场景
            Object variable = execution.getVariable(key);
            if (variable == null || CollUtil.isEmpty((List) variable)) {

                String processDefinitionId = execution.getProcessDefinitionId();
                String flowId = FlowableUtils.getFlowId(processDefinitionId, execution.getTenantId());

                //发起人为空
                SubProcessNode subProcessNode = (SubProcessNode) ParamDataStoreFactory.getInstance().getNode(flowId,
                        mainNodeId,
                        execution.getTenantId());

                Integer starterModeEmptyMode = subProcessNode.getStarterModeEmptyMode();
                if (starterModeEmptyMode == FlyFlowConstant.SubProcessStarterEmptyMode.SAME_AS_MAIN_STARTER) {
                    //同主流程发起人
                    return execution.getVariable(START_USER_MAIN_DEPTID_KEY);
                }
                if (starterModeEmptyMode == FlyFlowConstant.SubProcessStarterEmptyMode.SAME_AS_SUB_ADMIN) {
                    //子流程管理员
                    NodeUser nodeUser = BizHttpUtil.queryProcessAdminNodeUser(param1, execution.getTenantId()).getData();
                    String deptId = nodeUser.getDeptId();
                    if (CharSequenceUtil.isNotBlank(deptId)) {
                        return deptId;
                    }
                    UserDto userDto = BizHttpUtil.queryUserInfo(nodeUser.getId(), execution.getTenantId());

                    return userDto.getDeptIdList().get(0);
                }
                if (starterModeEmptyMode == FlyFlowConstant.SubProcessStarterEmptyMode.SAME_AS_MAIN_ADMIN) {
                    //主流程管理员
                    NodeUser nodeUser = BizHttpUtil.queryProcessAdminNodeUser(flowId, execution.getTenantId()).getData();
                    String deptId = nodeUser.getDeptId();
                    if (CharSequenceUtil.isNotBlank(deptId)) {
                        return deptId;
                    }
                    UserDto userDto = BizHttpUtil.queryUserInfo(nodeUser.getId(), execution.getTenantId());

                    return userDto.getDeptIdList().get(0);
                }

            }
            //表单有值
            List<NodeUser> nodeUsers = JsonUtil.parseArray(JsonUtil.toJSONString(variable), NodeUser.class);
            for (NodeUser nodeUser : nodeUsers) {
                String deptId = nodeUser.getDeptId();
                if (CharSequenceUtil.isNotBlank(deptId)) {
                    return deptId;
                }
                UserDto userDto = BizHttpUtil.queryUserInfo(nodeUser.getId(), execution.getTenantId());
                return userDto.getDeptIdList().get(0);
            }
            return null;

        }
        if (flag == 4) {
            //处理多实例表单主子流程参数传递
            Object variable = execution.getVariable(key);
            return CollUtil.newArrayList(variable);

        }
        if (flag == 5) {
            //子流程默认传递审批结果是通过
            return ApproveResultEnum.PASS.getValue();

        }
        if (flag == 6) {
            //子流程默认传递流程唯一id
            return IdUtil.fastSimpleUUID();

        }

        if (flag == 7) {
            //是否自动跳过
            return Convert.toBool(param1, false);

        }


        Object variable = execution.getVariable(key);
        log.info("调用活动 变量key:{} value:{} 子级映射关系:{}", key, variable, StrUtil.isBlankIfStr(param1) ? null :
                Base64.decodeStr(param1));

        if (CharSequenceUtil.equals(key, APPROVE_RESULT)) {
            Integer finalResult = execution.getVariable(CharSequenceUtil.format("{}_{}",
                            FlowableUtils.getFlowId(execution.getProcessDefinitionId(), execution.getTenantId()),
                            key),
                    Integer.class);
            if (finalResult == null) {
                //没有结果
                return new ArrayList<>();
            }
            SelectValue selectValue = new SelectValue();
            selectValue.setKey(String.valueOf(finalResult));
            selectValue.setValue(IBaseEnum.getLabelByValue(finalResult, ApproveResultEnum.class));

            return CollUtil.newArrayList(selectValue);

        }

        if (variable == null) {
            return "";
        }
        if (CharSequenceUtil.isNotBlank(param1)) {
            //有明细表单映射

            List<Map> dataList = new ArrayList<>();

            String s = Base64.decodeStr(param1);
            List<FormMappingData> formMappingData = JsonUtil.parseArray(s, FormMappingData.class);

            List<Map> mapList = Convert.toList(Map.class, variable);
            for (Map<String, Object> map : mapList) {
                Map<String, Object> data = new HashMap<>();
                Set<Map.Entry<String, Object>> entrySet = map.entrySet();
                for (Map.Entry<String, Object> entry : entrySet) {
                    //找到是否做了映射了
                    FormMappingData m =
                            formMappingData.stream().filter(w -> w.getField().equals(entry.getKey())).findFirst().orElse(null);

                    if (m != null) {
                        //找到映射关系
                        data.put(m.getValue(), entry.getValue());
                    }
                }

                dataList.add(data);
            }

            return dataList;

        }
        return variable;
    }

    /**
     * 延时节点 固定时间 来自表单的处理方法
     * @param execution
     * @param formId
     * @return
     */
    public String handleDelayNodeFixTimeFromForm(DelegateExecution execution, String formId) {

        Object variable = execution.getVariable(formId);


        if (StrUtil.isBlankIfStr(variable)) {
            return DateUtil.format(new DateTime(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }

        if (Convert.toStr(variable).length() == 10) {
            //日期
            return DateUtil.format(DateUtil.parseDate(variable.toString()), DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        }

        return DateUtil.format(DateUtil.parseDateTime(variable.toString()), DateTimeFormatter.ISO_LOCAL_DATE_TIME);

    }
}

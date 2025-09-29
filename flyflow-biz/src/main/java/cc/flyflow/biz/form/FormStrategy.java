package cc.flyflow.biz.form;

import cc.flyflow.biz.entity.ProcessInstanceFormValueChangeRecord;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.FormChangeRecordDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.Condition;
import cc.flyflow.outer.api.dto.flow.GroupCondition;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 表单接口
 */
public interface FormStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(String key) {
        FormStrategyFactory.register(key, this);
    }

    /**
     * 判断两个值是否一致
     *
     * @param v1 第一个值
     * @param v2 第二个值
     * @return true表示一致
     */
    boolean isSameValue(Object v1, Object v2);

    /**
     * 获取创建表的列
     *
     * @param formItemVO
     * @return
     */
    List<Column> getDbDDLColumn(FormItemVO formItemVO);

    /**
     * 获取索引
     *
     * @param formItemVO
     * @return
     */
    default List<Index> getDbInex(FormItemVO formItemVO) {
        return new ArrayList<>();
    }

    /**
     * 处理空值
     *
     * @param value
     * @return
     */
    default Object handleBlankValue(Object value) {
        return value;
    }

    default void handleFormBlankValue(FormItemVO formItemVO, Map<String, Object> variableMap) {
        Object value = variableMap.get(formItemVO.getId());
        Object o = FormStrategyFactory.getStrategy(formItemVO.getType()).handleBlankValue(value);

        FormItemVO.Props props = formItemVO.getProps();

        props.setValue(o);


    }

    /**
     * 查询sql的表字段
     *
     * @param formItemVO
     * @return
     */
    List<String> getDbInsertField(FormItemVO formItemVO);

    /**
     * 插入sql的值
     *
     * @param formItemVO
     * @param value
     * @return
     */
    List<Object> getDbInsertValue(FormItemVO formItemVO, Object value);

    /**
     * 检查字段格式
     *
     * @param value
     * @param formItemVO
     * @return
     */
    default R checkValue(Object value, FormItemVO formItemVO) {
        return R.success();
    }

    /**
     * 打印显示内容
     *
     * @param formItemVO
     * @param value
     * @return
     */
    String printShow(FormItemVO formItemVO, Object value);

    /**
     * 数据的长度
     *
     * @param s
     * @return
     */
    int length(String s);

    /**
     * 获取报表excel显示内容
     *
     * @param s
     * @param index
     * @return
     */
    String getExcelDataShow(String s, int index);

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    String getProcessInstanceExcelShow(String s);

    /**
     * 任务列表：待办任务 我的发起等 显示表单列表
     *
     * @param formItemVO 表单项目
     * @param s          表单值 字符串格式
     * @param permMap    表单权限集合
     * @return
     */
    default void buildTaskListFormShow(FormItemVO formItemVO, String s, List<Dict> formValueShowList,
                                       Map<String, String> permMap) {
        if (StrUtil.isBlank(s)) {
            formValueShowList.add(Dict.create().set("key", formItemVO.getName()).set("label", ""));
            return;
        }
        String perm = permMap.get(formItemVO.getId());
        if (StrUtil.isBlank(perm) || FlyFlowConstant.FormPermClass.HIDE.equals(perm)) {
            return;
        }

        String label = this.getProcessInstanceExcelShow(s);
        formValueShowList.add(Dict.create().set("key", formItemVO.getName()).set("label", label));
    }

    /**
     * 判断是否为空
     *
     * @param value
     * @param formItemVO
     * @param paramMap
     * @return
     */
    default boolean isBlank(Object value, FormItemVO formItemVO, Map<String, Object> paramMap) {
        return value == null;
    }

    /**
     * 是否包含动态表单
     *
     * @param formItemVO
     * @return
     */
    default boolean containDynamicForm(FormItemVO formItemVO) {
        List<FormItemVO.DynamicFormConfig> dynamicFormConfig1 = formItemVO.getDynamicFormConfig();
        if (CollUtil.isEmpty(dynamicFormConfig1)) {
            return false;
        }
        for (FormItemVO.DynamicFormConfig formConfig : dynamicFormConfig1) {

            if (formConfig.getCondition() == null || CollUtil.isEmpty(formConfig.getCondition().getConditionList())) {
                continue;
            }

            return true;

        }
        return false;
    }

    /**
     * 获取当前表单受影响的上级表单id
     *
     * @param formItemVO
     * @return
     */
    default void handleDynamicParentFormId(FormItemVO formItemVO, Map<String, List<String>> resultMap) {

        List<FormItemVO.DynamicFormConfig> dynamicFormConfig1 = formItemVO.getDynamicFormConfig();
        if (CollUtil.isEmpty(dynamicFormConfig1)) {
            return;
        }
        List<String> list = new ArrayList<>();
        for (FormItemVO.DynamicFormConfig formConfig : dynamicFormConfig1) {
            if (formConfig.getCondition() == null || CollUtil.isEmpty(formConfig.getCondition().getConditionList())) {
                continue;
            }
            List<GroupCondition> groupConditionList = formConfig.getCondition().getConditionList();
            for (GroupCondition groupCondition : groupConditionList) {
                List<Condition> conditionList = groupCondition.getConditionList();
                for (Condition condition : conditionList) {
                    String key = condition.getKey();
                    list.add(key);
                }
            }


        }
        resultMap.put(formItemVO.getId(), list);
    }

    /**
     * 处理表单的变更记录
     *
     * @param formItemVO
     * @param formValueChangeRecordList
     * @return
     */
    default Map<String, List<FormChangeRecordDto>> handValueChangeRecord(FormItemVO formItemVO, List<ProcessInstanceFormValueChangeRecord> formValueChangeRecordList) {
        Map<String, List<FormChangeRecordDto>> formChangeRecordMap = new HashMap<>();
        List<ProcessInstanceFormValueChangeRecord> collect = formValueChangeRecordList.stream().filter(w -> StrUtil.equals(w.getFormId(), formItemVO.getId())).collect(Collectors.toList());


        if (CollUtil.isEmpty(collect)) {
            return formChangeRecordMap;
        }
        List<FormChangeRecordDto> list = new ArrayList<>();

        Set<String> userIdSet = collect.stream().map(ProcessInstanceFormValueChangeRecord::getUserId).collect(Collectors.toSet());
        Map<String, UserDto> userDtoMap = ApiStrategyFactory.getStrategy().batchGetUser(userIdSet, null);

        for (ProcessInstanceFormValueChangeRecord processInstanceFormValueChangeRecord : collect) {
            String userId = processInstanceFormValueChangeRecord.getUserId();
            String oldValue = processInstanceFormValueChangeRecord.getOldValue();
            String newValue = processInstanceFormValueChangeRecord.getNewValue();

            UserDto userDto = userDtoMap.get(userId);

            FormChangeRecordDto formChangeRecordDto = new FormChangeRecordDto();
            formChangeRecordDto.setFormId(processInstanceFormValueChangeRecord.getFormId());
            formChangeRecordDto.setUserId(userId);
            formChangeRecordDto.setUserName(userDto.getName());
            formChangeRecordDto.setValue(JsonUtil.toObject(newValue));
            formChangeRecordDto.setOldValue(JsonUtil.toObject(oldValue));
            formChangeRecordDto.setDate(DateUtil.formatDateTime(processInstanceFormValueChangeRecord.getCreateTime()));


            list.add(formChangeRecordDto);
        }
        formChangeRecordMap.put(formItemVO.getId(), list);
        return formChangeRecordMap;
    }


    /**
     * 处理发起表单 默认值是发起人相关的 或者发起时间
     *
     * @param formItemVO
     */
    default void handleStartNodeDefaultValue(FormItemVO formItemVO) {

    }


    /**
     * 处理发起节点表单
     *
     * @param formItemVO
     * @param processParamMap
     * @param flowId
     * @param processInstanceId
     * @param formPerms
     */
    default void handleStartNodeForm(FormItemVO formItemVO, Map<String, Object> processParamMap, String flowId,
                                     String processInstanceId, Map<String, String> formPerms) {
        FormItemVO.Props formItemVOProps = formItemVO.getProps();


        if (CollUtil.isNotEmpty(processParamMap)) {
            Object o = processParamMap.get(formItemVO.getId());
            formItemVOProps.setValue(o);
            return;
        }

        FormStrategyFactory.getStrategy(formItemVO.getType()).handleStartNodeDefaultValue(formItemVO);

    }

    /**
     * 标记表单是否是空值
     *
     * @param formItemVO
     */
    default void markFormIsBlank(FormItemVO formItemVO) {
        FormItemVO.Props props = formItemVO.getProps();

        Object value = props.getValue();

        boolean blank = FormStrategyFactory.getStrategy(formItemVO.getType()).isBlank(value, formItemVO, null);
        //非只读的 不处理
        props.setIsBlank(blank);


    }

    /**
     * 获取表单空值
     *
     * @param formItemVO
     * @return
     */
    default Object getBlankValue(FormItemVO formItemVO) {

        return null;


    }

    /**
     * 处理表单权限问题
     *
     * @param formItemVO
     * @param formPerms
     * @param defaultPerm      默认权限
     * @param editPermReplaced 如果是编辑权限替换
     */
    default void handFormPerm(FormItemVO formItemVO, Map<String, String> formPerms, String defaultPerm, String editPermReplaced
    ) {
        String perm = formPerms.get(formItemVO.getId());


        formItemVO.setPerm(StrUtil.isBlankIfStr(perm) ? defaultPerm : perm);
        if (StrUtil.isNotBlank(editPermReplaced) && StrUtil.equals(formItemVO.getPerm(),
                FlyFlowConstant.FormPermClass.EDIT)) {
            formItemVO.setPerm(editPermReplaced);
        }
    }

    /**
     * 创建流程的时候 设置权限
     *
     * @param formItemVO
     * @param formPerms
     */
    default void handleFormPermAtCreateNode(FormItemVO formItemVO, Map<String, String> formPerms, String defaultPerm) {
        formPerms.putIfAbsent(formItemVO.getId(), defaultPerm);
    }

    /**
     * 设置表单值
     *
     * @param formItemVO
     * @param processParamMap
     */
    default void handFormValue(FormItemVO formItemVO, Map<String, Object> processParamMap) {
        FormItemVO.Props props = formItemVO.getProps();

        props.setValue(processParamMap.get(formItemVO.getId()));

    }

    /**
     * 获取表单排序索引
     *
     * @param formItemVO
     * @return
     */
    default Map<String, Integer> getFormIndex(FormItemVO formItemVO) {
        Map<String, Integer> map = new HashMap<>();
        Integer formIndex = formItemVO.getFormIndex();
        map.put(formItemVO.getId(), formIndex);
        return map;
    }

    /**
     * 从表单里获取表单值的map集合
     *
     * @param formItemVO
     * @return
     */
    default Object getFormMapValue(FormItemVO formItemVO) {
        return formItemVO.getProps().getValue();
    }

    /**
     * 数据表单抽取到集合中 这是为了在动态表单中获取最新的配置
     *
     * @param formItemVO
     * @param formItemVOMap
     */
    default void putDataFormToMap(FormItemVO formItemVO, Map<String, FormItemVO> formItemVOMap) {
        formItemVOMap.put(formItemVO.getId(), formItemVO);
    }

    /**
     * 将表单配置抽离到map中
     * 原始配置 不包含表单数据
     *
     * @param formItemVO
     * @param formItemVOMap
     * @param formIdList    表单id集合
     */
    default void putFormConfigToMap(FormItemVO formItemVO, Map<String, FormItemVO> formItemVOMap, List<String> formIdList) {
        formItemVOMap.put(formItemVO.getId(), formItemVO);
        formIdList.add(formItemVO.getId());
    }

    /**
     * 初始化表单配置
     *
     * @param formItemVO
     */
    default void initFormAtCreated(FormItemVO formItemVO) {

    }
}

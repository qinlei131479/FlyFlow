package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.utils.FormUtil;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.SelectValue;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SelectFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.SINGLE_SELECT.getValue());
    }

    /**
     * 判断两个值是否一致
     *
     * @param v1 第一个值
     * @param v2 第二个值
     * @return true表示一致
     */
    @Override
    public boolean isSameValue(Object v1, Object v2) {
        String jsonString1 = JsonUtil.toJSONString(v1);
        String jsonString2 = JsonUtil.toJSONString(v2);

        //都为空
        if (StrUtil.isAllBlank(jsonString1, jsonString2)) {
            return true;
        }
        //至少有一个不为空
        //如果有一个空的 肯定不一致
        if (StrUtil.isBlank(jsonString1) || StrUtil.isBlank(jsonString2)) {
            return false;
        }
        List<SelectValue> list1 = JsonUtil.parseArray(jsonString1, SelectValue.class);
        List<SelectValue> list2 = JsonUtil.parseArray(jsonString2, SelectValue.class);
        if (list1.size() != list2.size()) {
            //数量不一致 肯定不匹配
            return false;
        }
        for (int i = 0; i < list1.size(); i++) {
            //挨个判断每个值
            SelectValue relatedProcessValue1 = list1.get(i);
            SelectValue relatedProcessValue2 = list2.get(i);
            if (!relatedProcessValue1.getKey().equals(relatedProcessValue2.getKey())) {
                return false;
            }
        }


        return true;
    }

    /**
     * 获取创建表的列
     *
     * @param formItemVO
     * @return
     */
    @Override
    public List<Column> getDbDDLColumn(FormItemVO formItemVO) {
        List<Column> list = new ArrayList<>();

        {
            Column column = new Column(StrUtil.format("{}_key", formItemVO.getId()), "varchar", 100);
            column.setNullable(true);
            column.setIndex(true);
            column.setComment(formItemVO.getName());

            list.add(column);
        }


        {
            Column column = new Column(StrUtil.format("{}_value", formItemVO.getId()), "longtext", 0);
            column.setNullable(true);
            column.setComment(formItemVO.getName());

            list.add(column);
        }


        {
            Column column = new Column(StrUtil.format("{}", formItemVO.getId()), "longtext", 0);
            column.setNullable(true);
            column.setComment(formItemVO.getName());

            list.add(column);
        }

        return list;
    }

    /**
     * 获取索引
     *
     * @param formItemVO
     * @return
     */
    @Override
    public List<Index> getDbInex(FormItemVO formItemVO) {
        org.anyline.metadata.Index value = new org.anyline.metadata.Index();
        String key = StrUtil.format("{}_key", formItemVO.getId());
        value.addColumn(key);
        value.setUnique(false);
        value.setName(StrUtil.format("idx_{}",key));
        return CollUtil.newArrayList(value);
    }

    /**
     * 查询sql的表字段
     *
     * @param formItemVO
     * @return
     */
    @Override
    public List<String> getDbInsertField(FormItemVO formItemVO) {
        return CollUtil.newArrayList(
                StrUtil.format("{}_key", formItemVO.getId()),

                StrUtil.format("{}_value",
                        formItemVO.getId()),
                StrUtil.format("{}",
                        formItemVO.getId())
        );
    }

    /**
     * 插入sql的值
     *
     * @param formItemVO
     * @param value
     * @return
     */
    @Override
    public List<Object> getDbInsertValue(FormItemVO formItemVO, Object value) {
        List<SelectValue> selectValueList = BeanUtil.copyToList(JsonUtil.toList(value), SelectValue.class);

        if (CollUtil.isEmpty(selectValueList)) {
            return null;
        }
        String id = selectValueList.stream().map(w -> w.getKey()).collect(Collectors.joining("||"));
        String name = selectValueList.stream().map(w -> w.getValue()).collect(Collectors.joining("||"));

        return CollUtil.newArrayList(id, name, JsonUtil.toJSONString(selectValueList));
    }

    /**
     * 打印显示内容
     *
     * @param formItemVO
     * @param value
     * @return
     */
    @Override
    public String printShow(FormItemVO formItemVO, Object value) {
        if (value == null) {
            return null;
        }
        List<SelectValue> selectValueList = BeanUtil.copyToList(JsonUtil.toList(value), SelectValue.class);

        if (CollUtil.isEmpty(selectValueList)) {
            return null;
        }
        if (selectValueList.size() < 4) {
            return selectValueList.stream().map(w -> w.getValue()).collect(Collectors.joining(","));
        }
        String collect = selectValueList.subList(0, 3).stream().map(w -> w.getValue()).collect(Collectors.joining(","));
        return StrUtil.format("{}等{}个",collect,selectValueList.size());
    }

    /**
     * 数据的长度
     *
     * @param s
     * @return
     */
    @Override
    public int length(String s) {
        List<SelectValue> list = JsonUtil.parseArray(s, SelectValue.class);

        return list.size();
    }

    /**
     * 获取excel显示内容
     *
     * @param s
     * @param index
     * @return
     */
    @Override
    public String getExcelDataShow(String s, int index) {
        List<SelectValue> list = JsonUtil.parseArray(s, SelectValue.class);

        return list.get(index).getValue();
    }

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    @Override
    public String getProcessInstanceExcelShow(String s) {
        List<SelectValue> list = JsonUtil.parseArray(s, SelectValue.class);

        return list.stream().map(SelectValue::getValue).collect(Collectors.joining(","));

    }

    /**
     * 判断是否为空
     *
     * @param value
     * @param formItemVO
     * @param paramMap
     * @return
     */
    @Override
    public boolean isBlank(Object value, FormItemVO formItemVO, Map<String, Object> paramMap) {
        if(value==null){
            return true;
        }

        List<SelectValue> nodeUserList = JsonUtil.parseArray(JsonUtil.toJSONString(value), SelectValue.class);

        return CollUtil.isEmpty(nodeUserList);
    }

    /**
     * 处理选项
     *
     * @param formItemVO
     * @param processParamMap
     * @param flowId
     * @param processInstanceId
     */
    @Override
    public void handleSelectOptions(FormItemVO formItemVO, Map<String, Object> processParamMap, String flowId, String processInstanceId) {
        FormUtil.handSelectOptions(formItemVO, processParamMap, flowId, processInstanceId);

    }
}

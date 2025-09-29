package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.SelectValue;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
     * 获取表单空值
     *
     * @param formItemVO
     * @return
     */
    @Override
    public Object getBlankValue(FormItemVO formItemVO) {
        return new ArrayList<>();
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
            Column column = new Column(StrUtil.format("{}_value", formItemVO.getId()), "text", 0);
            column.setNullable(true);
            column.setComment(formItemVO.getName());

            list.add(column);
        }


        {
            Column column = new Column(StrUtil.format("{}", formItemVO.getId()), "text", 0);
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
        value.setName(StrUtil.format("idx_{}", key));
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
        return StrUtil.format("{}等{}个", collect, selectValueList.size());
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
        if (CollUtil.isEmpty(list)) {
            return "";
        }

        return list.stream().filter(Objects::nonNull).map(SelectValue::getValue).collect(Collectors.joining(","));

    }

    /**
     * 检查字段格式
     *
     * @param value
     * @param formItemVO
     * @return
     */
    @Override
    public R checkValue(Object value, FormItemVO formItemVO) {

        if (value == null) {
            return R.fail("字段值不能为空");
        }
        List<SelectValue> list = JsonUtil.parseArray(JsonUtil.toJSONString(value), SelectValue.class);
        if (CollUtil.isEmpty(list)) {
            return R.success();
        }
        if (list.size() > 1) {
            return R.fail("数量不能超过1个");
        }

        long count = list.stream().filter(Objects::isNull).count();
        if (count > 0) {
            return R.fail("字段值不能为空");
        }
        long count1 = list.stream().filter(w -> StrUtil.isBlank(w.getKey())).count();
        if (count1 > 0) {
            return R.fail("字段值不能为空");
        }

        return R.success();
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
        if (value == null) {
            return true;
        }

        List<SelectValue> nodeUserList = JsonUtil.parseArray(JsonUtil.toJSONString(value), SelectValue.class);

        return CollUtil.isEmpty(nodeUserList);
    }

}

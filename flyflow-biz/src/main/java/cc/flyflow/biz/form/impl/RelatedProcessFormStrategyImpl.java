package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.RelatedProcessValue;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class RelatedProcessFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.RELATED_PROCESS.getValue());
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
        if (CharSequenceUtil.isAllBlank(jsonString1, jsonString2)) {
            return true;
        }
        //至少有一个不为空
        //如果有一个空的 肯定不一致
        if (CharSequenceUtil.isBlank(jsonString1) || CharSequenceUtil.isBlank(jsonString2)) {
            return false;
        }
        List<RelatedProcessValue> list1 = JsonUtil.parseArray(jsonString1, RelatedProcessValue.class);
        List<RelatedProcessValue> list2 = JsonUtil.parseArray(jsonString2, RelatedProcessValue.class);
        if (list1.size() != list2.size()) {
            //数量不一致 肯定不匹配
            return false;
        }
        for (int i = 0; i < list1.size(); i++) {
            //挨个判断每个值
            RelatedProcessValue relatedProcessValue1 = list1.get(i);
            RelatedProcessValue relatedProcessValue2 = list2.get(i);
            if (!relatedProcessValue1.getProcessInstanceId().equals(relatedProcessValue2.getProcessInstanceId())) {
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

        Column columnKey = new Column(CharSequenceUtil.format("{}_key", formItemVO.getId()), "text", 0);
        columnKey.setNullable(true);
        columnKey.setComment(formItemVO.getName());

        list.add(columnKey);

        Column columnValue = new Column(CharSequenceUtil.format("{}_value", formItemVO.getId()), "text", 0);
        columnValue.setNullable(true);
        columnValue.setComment(formItemVO.getName());

        list.add(columnValue);

        Column column = new Column(CharSequenceUtil.format("{}", formItemVO.getId()), "text", 0);
        column.setNullable(true);
        column.setComment(formItemVO.getName());

        list.add(column);


        return list;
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
                CharSequenceUtil.format("{}_key", formItemVO.getId()),

                CharSequenceUtil.format("{}_value",
                        formItemVO.getId()),
                CharSequenceUtil.format("{}",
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
        List<RelatedProcessValue> selectValueList = BeanUtil.copyToList(JsonUtil.toList(value), RelatedProcessValue.class);

        if (CollUtil.isEmpty(selectValueList)) {
            return new ArrayList<>();
        }
        String id = selectValueList.stream().map(RelatedProcessValue::getProcessInstanceId).collect(Collectors.joining("||"));
        String name = selectValueList.stream().map(RelatedProcessValue::getProcessName).collect(Collectors.joining("||"));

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
        List<RelatedProcessValue> selectValueList = BeanUtil.copyToList(JsonUtil.toList(value), RelatedProcessValue.class);

        if (CollUtil.isEmpty(selectValueList)) {
            return null;
        }
        if (selectValueList.size() < 4) {
            return selectValueList.stream().map(w -> w.getProcessName()).collect(Collectors.joining(","));
        }
        String collect = selectValueList.subList(0, 3).stream().map(w -> w.getProcessName()).collect(Collectors.joining(","));
        return CharSequenceUtil.format("{}等{}个", collect, selectValueList.size());
    }

    /**
     * 数据的长度
     *
     * @param s
     * @return
     */
    @Override
    public int length(String s) {
        List<RelatedProcessValue> list = JsonUtil.parseArray(s, RelatedProcessValue.class);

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
        List<RelatedProcessValue> list = JsonUtil.parseArray(s, RelatedProcessValue.class);

        return list.get(index).getProcessName();
    }

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    @Override
    public String getProcessInstanceExcelShow(String s) {
        List<RelatedProcessValue> list = JsonUtil.parseArray(s, RelatedProcessValue.class);

        return list.stream().map(w -> w.getProcessName()).collect(Collectors.joining(","));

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
        List<RelatedProcessValue> nodeUserList = JsonUtil.parseArray(JsonUtil.toJSONString(value), RelatedProcessValue.class);

        return CollUtil.isEmpty(nodeUserList);
    }
}

package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.DbKeyWordPool.VARCHAR;

@Component
public class DateTimeRangeFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.DATE_TIME_RANGE.getValue());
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
        List<String> list1 = JsonUtil.parseArray(jsonString1, String.class);
        List<String> list2 = JsonUtil.parseArray(jsonString2, String.class);
        if (list1.size() != list2.size()) {
            return false;
        }
        for (int i = 0; i < list1.size(); i++) {
            boolean equals = CharSequenceUtil.equals(list2.get(i), list1.get(i));
            if (!equals) {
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


        String db0Key = "{}_db_0";
        Column column0 = new Column(CharSequenceUtil.format(db0Key, formItemVO.getId()), "datetime", 0);
            column0.setNullable(true);
            column0.setComment(CharSequenceUtil.format("{}_0", formItemVO.getName()));
            list.add(column0);

        String db1Key = "{}_db_1";
        Column column1 = new Column(CharSequenceUtil.format(db1Key, formItemVO.getId()), "datetime", 0);
            column1.setNullable(true);
            column1.setComment(CharSequenceUtil.format("{}_1", formItemVO.getName()));

            list.add(column1);

            Column column = new Column(CharSequenceUtil.format("{}", formItemVO.getId()), VARCHAR, 100);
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
        return CollUtil.newArrayList(CharSequenceUtil.format("{}_db_0", formItemVO.getId()), CharSequenceUtil.format("{}_db_1",
                formItemVO.getId()), CharSequenceUtil.format("{}",
                formItemVO.getId()));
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

        if (StrUtil.isBlankIfStr(value)) {
            return new ArrayList<>();
        }

        List<String> strings = JsonUtil.parseArray(JsonUtil.toJSONString(value), String.class);

        if (CollUtil.isEmpty(strings)) {
            return new ArrayList<>();
        }
        return CollUtil.newArrayList(DateUtil.parseDateTime(strings.get(0)), DateUtil.parseDateTime(strings.get(1)),
                JsonUtil.toJSONString(value));

    }

    /**
     * 检查字段格式
     *
     * @param value
     * @param formItemVO
     * @return
     */
    @Override
    public R<Object> checkValue(Object value, FormItemVO formItemVO) {

        List<String> strings = JsonUtil.parseArray(JsonUtil.toJSONString(value), String.class);
        if (CollUtil.isEmpty(strings)) {
            return R.success();
        }

        for (String dateVal : strings) {
            boolean date = cc.flyflow.outer.api.utils.DateUtil.isDateTime(dateVal);
            if (!date) {
                return R.fail("字段格式错误");
            }
        }


        return R.success();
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

        List<String> list = JsonUtil.parseArray(JsonUtil.toJSONString(value), String.class);

        return CollUtil.join(list, ",");
    }

    /**
     * 数据的长度
     *
     * @param s
     * @return
     */
    @Override
    public int length(String s) {
        return 1;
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
        List<String> list = JsonUtil.parseArray(s, String.class);
        return CollUtil.join(list, ",");

    }

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    @Override
    public String getProcessInstanceExcelShow(String s) {
        List<String> list = JsonUtil.parseArray(s, String.class);
        return CollUtil.join(list, ",");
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
        if (value == null || StrUtil.isBlankIfStr(value)) {

            return true;
        }
        List<String> list = JsonUtil.parseArray(JsonUtil.toJSONString(value), String.class);
        if (list.size() != 2) {
            return true;
        }
        return list.stream().anyMatch(CharSequenceUtil::isBlank);
    }


}

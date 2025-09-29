package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class TimeRangeFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.TIME_RANGE.getValue());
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
        List<String> list1 = JsonUtil.parseArray(jsonString1, String.class);
        List<String> list2 = JsonUtil.parseArray(jsonString2, String.class);
        if (list1.size() != list2.size()) {
            return false;
        }
        for (int i = 0; i < list1.size(); i++) {
            boolean equals = StrUtil.equals(list2.get(i), list1.get(i));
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

        {
            Column column = new Column(StrUtil.format("{}_db_0", formItemVO.getId()), "datetime", 0);
            column.setNullable(true);
            column.setComment(StrUtil.format("{}_0", formItemVO.getName()));
            list.add(column);
        }

        {
            Column column = new Column(StrUtil.format("{}_db_1", formItemVO.getId()), "datetime", 0);
            column.setNullable(true);
            column.setComment(StrUtil.format("{}_1", formItemVO.getName()));

            list.add(column);
        }

        {
            Column column = new Column(StrUtil.format("{}", formItemVO.getId()), "varchar", 100);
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
        Index value0 = new Index();
        String key0 = StrUtil.format("{}_db_0", formItemVO.getId());
        value0.addColumn(key0);
        value0.setUnique(false);
        value0.setName(StrUtil.format("idx_{}_0", key0));


        Index value1 = new Index();
        String key1 = StrUtil.format("{}_db_1", formItemVO.getId());
        value1.addColumn(key1);
        value1.setUnique(false);
        value1.setName(StrUtil.format("idx_{}_1", key1));
        return CollUtil.newArrayList(value0, value1);
    }

    /**
     * 查询sql的表字段
     *
     * @param formItemVO
     * @return
     */
    @Override
    public List<String> getDbInsertField(FormItemVO formItemVO) {
        return CollUtil.newArrayList(StrUtil.format("{}_db_0", formItemVO.getId()), StrUtil.format("{}_db_1",
                formItemVO.getId()), StrUtil.format("{}",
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
            return null;
        }

        List<String> strings = JsonUtil.parseArray(JsonUtil.toJSONString(value), String.class);

        if (CollUtil.isEmpty(strings)) {
            return null;
        }
        return CollUtil.newArrayList(DateUtil.parseDateTime("2000-01-01 " + strings.get(0)), DateUtil.parseDateTime(
                        "2000-01-01 " + strings.get(1)),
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
    public R checkValue(Object value, FormItemVO formItemVO) {

        List<String> strings = JsonUtil.parseArray(JsonUtil.toJSONString(value), String.class);
        if (CollUtil.isEmpty(strings)) {
            return R.success();
        }

        for (String dateVal : strings) {
            boolean date = cc.flyflow.outer.api.utils.DateUtil.isTime(dateVal);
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
        boolean b = list.stream().anyMatch(StrUtil::isBlank);
        return b;
    }


}

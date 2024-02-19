package com.cxygzl.biz.form.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.cxygzl.biz.form.FormStrategy;
import com.cxygzl.common.constants.FormTypeEnum;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.dto.flow.FormItemVO;
import com.cxygzl.common.utils.JsonUtil;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class DateTimeFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.DATE_TIME.getType());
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
        if(StrUtil.isAllBlank(jsonString1,jsonString2)){
            return true;
        }
        //至少有一个不为空
        //如果有一个空的 肯定不一致
        if(StrUtil.isBlank(jsonString1)||StrUtil.isBlank(jsonString2)){
            return false;
        }


        return StrUtil.equals(jsonString1,jsonString2);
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
            Column column = new Column(StrUtil.format("{}_db", formItemVO.getId()), "datetime", 0);
            column.setNullable(true);
            column.setComment(formItemVO.getName());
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
        org.anyline.metadata.Index value = new org.anyline.metadata.Index();
        String key = StrUtil.format("{}_db", formItemVO.getId());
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
        return CollUtil.newArrayList(StrUtil.format("{}_db", formItemVO.getId()), StrUtil.format("{}",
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
    public List<String> getDbInsertValue(FormItemVO formItemVO, Object value) {
        if (value == null) {
            return null;
        }

        String type = formItemVO.getType();
        String dateVal = value.toString();

        return CollUtil.newArrayList(DateUtil.formatDateTime(DateUtil.parseDateTime(dateVal)), dateVal);

    }

    /**
     * 检查字段格式
     *
     * @param value
     * @return
     */
    @Override
    public R checkValue(Object value) {
        String dateVal = value.toString();

        boolean date = com.cxygzl.common.utils.DateUtil.isDateTime(dateVal);
        return date?R.success():R.fail("字段格式错误");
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

        String dateVal = value.toString();
        return dateVal;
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
        return s;
    }

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    @Override
    public String getProcessInstanceExcelShow(String s) {
        return s;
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
        return StrUtil.isBlankIfStr(value);
    }
}

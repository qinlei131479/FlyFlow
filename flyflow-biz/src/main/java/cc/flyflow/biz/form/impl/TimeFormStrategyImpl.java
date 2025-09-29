package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.DateUtil;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.util.StrUtil;
import org.anyline.metadata.Column;
import org.anyline.metadata.Index;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
public class TimeFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.TIME.getValue());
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


        return StrUtil.equals(jsonString1, jsonString2);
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
    public List<Object> getDbInsertValue(FormItemVO formItemVO, Object value) {
        if (value == null) {
            return null;
        }

        String type = formItemVO.getType();
        String dateVal = value.toString();


        return CollUtil.newArrayList(cn.hutool.core.date.DateUtil.parseDateTime("2000-01-01 " + dateVal), dateVal);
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
        String dateVal = value.toString();

        boolean date = DateUtil.isTime(dateVal);
        return date ? R.success() : R.fail("字段格式错误");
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

    /**
     * 处理发起表单 默认值是发起人相关的 或者发起时间
     *
     * @param formItemVO
     */
    @Override
    public void handleStartNodeDefaultValue(FormItemVO formItemVO) {
        FormItemVO.Props formItemVOProps = formItemVO.getProps();
        Boolean defaultRoot = formItemVOProps.getDefaultRoot();
        if (defaultRoot != null && defaultRoot) {
            //处理默认值


            formItemVOProps.setValue(cn.hutool.core.date.DateUtil.format(new Date(), DatePattern.NORM_TIME_PATTERN));
        }
    }
}

package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.AreaFormValue;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class AreaFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.AREA.getValue());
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
        //都不为空
        AreaFormValue areaFormValue1 = JsonUtil.parseObject(jsonString1, AreaFormValue.class);
        AreaFormValue areaFormValue2 = JsonUtil.parseObject(jsonString2, AreaFormValue.class);

        return StrUtil.equals(areaFormValue1.getCode(), areaFormValue2.getCode());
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
            Column column = new Column(StrUtil.format("{}_code", formItemVO.getId()), "varchar", 20);
            column.setNullable(true);
            column.setComment(formItemVO.getName());
            list.add(column);
        }
        {
            Column column = new Column(StrUtil.format("{}_name", formItemVO.getId()), "varchar", 100);
            column.setNullable(true);
            column.setComment(formItemVO.getName());
            list.add(column);
        }
        {
            Column column = new Column(StrUtil.format("{}", formItemVO.getId()), "varchar", 1000);
            column.setNullable(true);
            column.setComment(formItemVO.getName());
            list.add(column);
        }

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
                StrUtil.format("{}_code", formItemVO.getId()),
                StrUtil.format("{}_name", formItemVO.getId()),
                StrUtil.format("{}", formItemVO.getId())
        );
    }

    /**
     * 获取表单空值
     *
     * @param formItemVO
     * @return
     */
    @Override
    public Object getBlankValue(FormItemVO formItemVO) {
        return new AreaFormValue();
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
        AreaFormValue areaFormValue = JsonUtil.parseObject(JsonUtil.toJSONString(value), AreaFormValue.class);
        if (!StrUtil.isAllNotBlank(areaFormValue.getCode(), areaFormValue.getName())) {
            return null;
        }

        return CollUtil.newArrayList(areaFormValue.getCode(), areaFormValue.getName(), JsonUtil.toJSONString(areaFormValue));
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
        try {
            AreaFormValue areaFormValue = JsonUtil.parseObject(JsonUtil.toJSONString(value), AreaFormValue.class);
            return R.success();
        } catch (Exception e) {

        }

        return R.fail("字段格式错误");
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
        AreaFormValue areaFormValue = JsonUtil.parseObject(JsonUtil.toJSONString(value), AreaFormValue.class);
        return areaFormValue.getName();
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
        AreaFormValue areaFormValue = JsonUtil.parseObject(s, AreaFormValue.class);
        return areaFormValue.getName();
    }

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    @Override
    public String getProcessInstanceExcelShow(String s) {
        AreaFormValue areaFormValue = JsonUtil.parseObject(s, AreaFormValue.class);
        return areaFormValue.getName();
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
        AreaFormValue areaFormValue = JsonUtil.parseObject(JsonUtil.toJSONString(value), AreaFormValue.class);
        return StrUtil.isBlankIfStr(areaFormValue.getCode());
    }
}

package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.CascadeFormValue;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class AsyncCascadeFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.ASYNC_CASCADE.getValue());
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
        CascadeFormValue areaFormValue1 = JsonUtil.parseObject(jsonString1, CascadeFormValue.class);
        CascadeFormValue areaFormValue2 = JsonUtil.parseObject(jsonString2, CascadeFormValue.class);

        return StrUtil.equals(areaFormValue1.getKey(), areaFormValue2.getKey());

    }

    /**
     * 获取表单空值
     *
     * @param formItemVO
     * @return
     */
    @Override
    public Object getBlankValue(FormItemVO formItemVO) {
        return new CascadeFormValue();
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
        CascadeFormValue areaFormValue = JsonUtil.parseObject(JsonUtil.toJSONString(value), CascadeFormValue.class);
        if (!StrUtil.isAllNotBlank(areaFormValue.getKey(), areaFormValue.getLabel())) {
            return null;
        }

        return CollUtil.newArrayList(areaFormValue.getKey(), areaFormValue.getLabel(), JsonUtil.toJSONString(areaFormValue));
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
            CascadeFormValue areaFormValue = JsonUtil.parseObject(JsonUtil.toJSONString(value), CascadeFormValue.class);
            if (StrUtil.hasBlank(areaFormValue.getKey(), areaFormValue.getLabel()) && !StrUtil.isAllBlank(areaFormValue.getKey(),
                    areaFormValue.getLabel())) {
                return R.fail("字段内容格式错误");
            }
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

        CascadeFormValue areaFormValue = JsonUtil.parseObject(JsonUtil.toJSONString(value), CascadeFormValue.class);
        return CollUtil.join(areaFormValue.getLabelList(), " / ");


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

        CascadeFormValue areaFormValue = JsonUtil.parseObject(s, CascadeFormValue.class);
        return CollUtil.join(areaFormValue.getLabelList(), " / ");


    }

    /**
     * 获取流程详情 excel显示
     *
     * @param s
     * @return
     */
    @Override
    public String getProcessInstanceExcelShow(String s) {


        CascadeFormValue areaFormValue = JsonUtil.parseObject(s, CascadeFormValue.class);
        return CollUtil.join(areaFormValue.getLabelList(), " / ");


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
        log.info("异步级联数据:{}", JsonUtil.toJSONString(value));
        CascadeFormValue areaFormValue = JsonUtil.parseObject(JsonUtil.toJSONString(value), CascadeFormValue.class);
        return CollUtil.isEmpty(areaFormValue.getValue());
    }


}

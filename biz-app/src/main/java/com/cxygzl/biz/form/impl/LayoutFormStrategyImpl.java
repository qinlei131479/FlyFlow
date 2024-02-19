package com.cxygzl.biz.form.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.text.StrBuilder;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSONObject;
import com.cxygzl.biz.form.FormStrategy;
import com.cxygzl.biz.form.FormStrategyFactory;
import com.cxygzl.biz.utils.FormUtil;
import com.cxygzl.common.constants.FormTypeEnum;
import com.cxygzl.common.dto.flow.FormItemVO;
import com.cxygzl.common.utils.JsonUtil;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class LayoutFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.LAYOUT.getType());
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
            Column column = new Column(StrUtil.format("{}", formItemVO.getId()), "longtext", 0);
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
    public List<String> getDbInsertValue(FormItemVO formItemVO, Object value) {
        List<?> list = com.cxygzl.common.utils.JsonUtil.toList(value);


        if (CollUtil.isEmpty(list)) {
            return null;
        }

        return CollUtil.newArrayList(JsonUtil.toJSONString(list));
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

        List<JSONObject> jsonArray = JsonUtil.parseArray(JsonUtil.toJSONString(value));

        Object oriForm = formItemVO.getProps().getOriForm();



        List<List<Dict>> list=new ArrayList();

        for (JSONObject map : jsonArray) {
            List<Dict> l=new ArrayList();

            List<FormItemVO> subItemList = com.cxygzl.common.utils.JsonUtil.toList(FormItemVO.class, oriForm);
            for (FormItemVO itemVO : subItemList) {

                if (itemVO.getPrintable() != null && !itemVO.getPrintable()) {
                    continue;
                }



                Object value1 = map.get(itemVO.getId());

                FormUtil.handDefaultNullValue(itemVO, value1);


                Dict formItem = Dict.create()
                        .set("formId", itemVO.getId())
                        .set("formName", itemVO.getName())
                        .set("formType", itemVO.getType())
                        .set("formValue", value1);
                //处理表单显示
                String printShow = FormStrategyFactory.getStrategy(itemVO.getType()).printShow(formItemVO,value1);
                formItem.set("formValueShow",printShow);
                l.add(formItem);

            }
            list.add(l);
        }
        List<FormItemVO> subItemList = com.cxygzl.common.utils.JsonUtil.toList(FormItemVO.class, oriForm);

        String format = StrUtil.format("<table style=\"width: 100%;\">" +
                "<tbody>" +
                "<tr>" +
                "{}" +
                "</tr>" +

                "{}</tbody>" +
                "</table>");

        StrBuilder titleBuilder=new StrBuilder();
        for (FormItemVO itemVO : subItemList) {
            String f = StrUtil.format("<th colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</th>", itemVO.getName());
            titleBuilder.append(f);
        }



        StrBuilder contentStrBuilder=new StrBuilder();

        for (List<Dict> dicts : list) {
            StrBuilder strBuilder=new StrBuilder();
            for (FormItemVO itemVO : subItemList) {
                String id = itemVO.getId();
                Dict d = dicts.stream().filter(w -> StrUtil.equals(w.getStr("formId"), id)).findFirst().orElse(null);
                String format1 = StrUtil.format("<td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</td>", d == null ? "" : d.getStr(
                        "formValueShow"));
                strBuilder.append(format1);
            }
            String format1 = StrUtil.format("<tr>{}</tr>", strBuilder.toString());
            contentStrBuilder.append(format1);
        }


        String format1 = StrUtil.format(format, titleBuilder.toString(), contentStrBuilder.toString());
        return format1;
    }

    /**
     * 数据的长度
     *
     * @param s
     * @return
     */
    @Override
    public int length(String s) {
        return 0;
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
        return null;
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

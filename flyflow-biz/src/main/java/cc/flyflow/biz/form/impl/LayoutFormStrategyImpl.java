package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrBuilder;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.log.StaticLog;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class LayoutFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.LAYOUT.getValue());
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
     * 是否包含动态表单
     *
     * @param formItemVO
     * @return
     */
    @Override
    public boolean containDynamicForm(FormItemVO formItemVO) {

        //先判断本身是否是动态表单
        boolean self = FormStrategy.super.containDynamicForm(formItemVO);
        if (self) {
            return true;
        }


        Object oriForm = formItemVO.getProps().getOriForm();


        List<FormItemVO> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<FormItemVO>>() {
                });
        for (FormItemVO itemVO : list) {

            boolean b = FormStrategyFactory.getStrategy(itemVO.getType()).containDynamicForm(itemVO);


            if (b) {
                return true;
            }
        }

        return false;
    }

    /**
     * 获取当前表单受影响的上级表单id
     *
     * @param formItemVO
     * @param resultMap
     * @return
     */
    @Override
    public void handleDynamicParentFormId(FormItemVO formItemVO, Map<String, List<String>> resultMap) {
        //先处理本身的
        FormStrategy.super.handleDynamicParentFormId(formItemVO, resultMap);
        Object oriForm = formItemVO.getProps().getOriForm();
        List<FormItemVO> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<FormItemVO>>() {
                });
        for (FormItemVO itemVO : list) {
            FormStrategyFactory.getStrategy(itemVO.getType()).handleDynamicParentFormId(itemVO, resultMap);
        }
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


        Column column = new Column(CharSequenceUtil.format("{}", formItemVO.getId()), "text", 0);
        column.setNullable(true);
        column.setComment(formItemVO.getName());
        list.add(column);


        return list;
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

        Object oriForm = formItemVO.getProps().getOriForm();
        List<FormItemVO> subList = JsonUtil.toList(FormItemVO.class, oriForm);


        List<Object> valueList = JsonUtil.toList(Object.class, value);
        for (Object o1 : valueList) {
            Map<String, Object> map = Convert.toMap(String.class, Object.class, o1);

            for (FormItemVO itemVO : subList) {
                Object o = map.get(itemVO.getId());
                if (o == null || StrUtil.isBlankIfStr(o)) {
                    continue;
                }
                R<Object> r = FormStrategyFactory.getStrategy(itemVO.getType()).checkValue(o, itemVO);
                if (!r.isOk()) {
                    return r;
                }
            }
        }


        return R.success();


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
        List<?> list = JsonUtil.toList(value);


        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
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

        List<Map<String, Object>> jsonArray = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<>());

        Object oriForm = formItemVO.getProps().getOriForm();


        List<List<Dict>> list = new ArrayList<>();

        for (Map<String, Object> map : jsonArray) {
            List<Dict> l = new ArrayList<>();

            List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, oriForm);
            for (FormItemVO itemVO : subItemList) {

                if (itemVO.getPrintable() != null && !itemVO.getPrintable()) {
                    continue;
                }


                Object value1 = map.get(itemVO.getId());

                FormStrategyFactory.getStrategy(itemVO.getType()).handleFormBlankValue(itemVO, map);


                Dict formItem = Dict.create()
                        .set("formId", itemVO.getId())
                        .set("formName", itemVO.getName())
                        .set("formType", itemVO.getType())
                        .set("formValue", value1);
                //处理表单显示
                String printShow = FormStrategyFactory.getStrategy(itemVO.getType()).printShow(itemVO, value1);
                formItem.set("formValueShow", Convert.toStr(printShow, ""));

                l.add(formItem);

            }
            list.add(l);
        }
        List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, oriForm);

        String format = CharSequenceUtil.format("<table style=\"width: 100%;\">" +
                "<tbody>" +
                "<tr>" +
                "{}" +
                "</tr>" +

                "{}</tbody>" +
                "</table>");

        StrBuilder titleBuilder = new StrBuilder();

        //先增加一个序号
        titleBuilder.append(CharSequenceUtil.format("<th colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</th>", "序号"));
        for (FormItemVO itemVO : subItemList) {
            titleBuilder.append(CharSequenceUtil.format("<th colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</th>", itemVO.getName()));
        }


        StrBuilder contentStrBuilder = new StrBuilder();

        //合计的表单金额集合
        Map<String, BigDecimal> sumMap = new HashMap<>();

        int index = 1;
        for (List<Dict> dicts : list) {
            StrBuilder strBuilder = new StrBuilder();
            strBuilder.append(CharSequenceUtil.format("<td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</td>", index++));
            for (FormItemVO itemVO : subItemList) {
                String id = itemVO.getId();
                Dict d = dicts.stream().filter(w -> CharSequenceUtil.equals(w.getStr("formId"), id)).findFirst().orElse(null);
                String format1 = CharSequenceUtil.format("<td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</td>", d == null ? "" : d.getStr(
                        "formValueShow"));
                strBuilder.append(format1);

                //判断是否是合计
                if (Convert.toBool(itemVO.getProps().getSum(), false) && d != null) {
                    String formValue = d.getStr("formValue");
                    if (StrUtil.isNotBlank(formValue)) {
                        sumMap.put(id, sumMap.getOrDefault(id, BigDecimal.ZERO).add(new BigDecimal(formValue)));
                    }
                }
            }
            String format1 = CharSequenceUtil.format("<tr style=\"text-align:center\">{}</tr>", strBuilder.toString());
            contentStrBuilder.append(format1);
        }
        //判断是否有合计
        if (CollUtil.isNotEmpty(sumMap)) {
            StrBuilder strBuilder = new StrBuilder();
            strBuilder.append(CharSequenceUtil.format("<td   colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</td>", "合计"));
            for (FormItemVO itemVO : subItemList) {
                String id = itemVO.getId();
                String format1 = CharSequenceUtil.format("<td  colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</td>",
                        ObjectUtil.defaultIfNull(sumMap.get(id), "")
                );
                strBuilder.append(format1);


            }
            String format1 = CharSequenceUtil.format("<tr style=\"text-align:center\">{}</tr>", strBuilder.toString());
            contentStrBuilder.append(format1);
        }

        return CharSequenceUtil.format(format, titleBuilder.toString(), contentStrBuilder.toString());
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
     * 任务列表：待办任务 我的发起等 显示表单列表
     *
     * @param formItemVO
     * @param s
     * @param formValueShowList
     * @param permMap
     * @return
     */
    @Override
    public void buildTaskListFormShow(FormItemVO formItemVO, String s, List<Dict> formValueShowList, Map<String, String> permMap) {
        Object oriForm = formItemVO.getProps().getOriForm();

        List<Map<String, Object>> mapList = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<Map<String, Object>>>() {
        });
        if (mapList == null) {
            return;
        }
        for (Map<String, Object> map : mapList) {
            List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, oriForm);
            for (FormItemVO itemVO : subItemList) {
                FormStrategyFactory.getStrategy(itemVO.getType()).buildTaskListFormShow(itemVO,
                        JsonUtil.toJSONString(map.get(itemVO.getId())), formValueShowList, permMap);
            }
        }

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
     * 处理发起节点表单
     *
     * @param formItemVO
     * @param processParamMap
     * @param flowId
     * @param processInstanceId
     * @param formPerms
     */
    @Override
    public void handleStartNodeForm(FormItemVO formItemVO, Map<String, Object> processParamMap, String flowId, String processInstanceId, Map<String, String> formPerms) {
        FormItemVO.Props formItemVOProps = formItemVO.getProps();
        //明细
        Object oriForm = formItemVOProps.getOriForm();
        List<FormItemVO> subList = JsonUtil.toList(FormItemVO.class, oriForm);
        for (FormItemVO itemVO : subList) {
            String perm1 = MapUtil.getStr(formPerms, itemVO.getId(), FlyFlowConstant.FormPermClass.EDIT);
            itemVO.setPerm(perm1);

            FormStrategyFactory.getStrategy(itemVO.getType()).handleStartNodeForm(itemVO, processParamMap, flowId,
                    processInstanceId, formPerms);


        }
        //保存原始表单
        formItemVOProps.setOriForm(BeanUtil.copyToList(subList, FormItemVO.class));

        List<List<FormItemVO>> list = new ArrayList<>();
        list.add(subList);

        formItemVOProps.setValue(list);


        if (CharSequenceUtil.isNotBlank(processInstanceId)) {

            List<Map<String, Object>> subParamList = MapUtil.get(processParamMap, formItemVO.getId(),
                    new cn.hutool.core.lang.TypeReference<List<Map<String, Object>>>() {
                    });


            List<List<FormItemVO>> l = new ArrayList<>();
            for (Map<String, Object> map : subParamList) {
                List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, oriForm);
                for (FormItemVO itemVO : subItemList) {

                    FormStrategyFactory.getStrategy(itemVO.getType()).handleFormBlankValue(itemVO, map);


                }
                l.add(subItemList);
            }
            formItemVOProps.setValue(l);
        }
    }

    /**
     * 标记表单是否是空值
     *
     * @param formItemVO
     */
    @Override
    public void markFormIsBlank(FormItemVO formItemVO) {

        Object value = formItemVO.getProps().getValue();

        List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
        for (List<FormItemVO> formItemVOS : list) {
            for (FormItemVO itemVO : formItemVOS) {
                FormStrategyFactory.getStrategy(itemVO.getType()).markFormIsBlank(itemVO);
            }
        }
        formItemVO.getProps().setValue(list);
    }

    /**
     * 获取表单排序索引
     *
     * @param formItemVO
     * @return
     */
    @Override
    public Map<String, Integer> getFormIndex(FormItemVO formItemVO) {

        Map<String, Integer> map = new HashMap<>();

        Object formConfigList = formItemVO.getProps().getOriForm();


        List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, formConfigList);
        for (FormItemVO itemVO : subItemList) {
            Map<String, Integer> formIndex = FormStrategyFactory.getStrategy(itemVO.getType()).getFormIndex(itemVO);
            map.putAll(formIndex);
        }

        return map;

    }

    /**
     * 处理表单权限问题
     *
     * @param formItemVO
     * @param formPerms
     * @param defaultPerm
     * @param editPermReplaced
     */
    @Override
    public void handFormPerm(FormItemVO formItemVO, Map<String, String> formPerms, String defaultPerm, String editPermReplaced) {


        String perm = formPerms.get(formItemVO.getId());


        if (CharSequenceUtil.isBlank(perm)) {
            StaticLog.info("表单id：{} 权限为空", formItemVO.getId());
        }

        formItemVO.setPerm(StrUtil.isBlankIfStr(perm) ? defaultPerm : perm);
        if (CharSequenceUtil.isNotBlank(editPermReplaced) && CharSequenceUtil.equalsAny(formItemVO.getPerm(),
                FlyFlowConstant.FormPermClass.EDIT,
                FlyFlowConstant.FormPermClass.REQUIRED
        )) {
            formItemVO.setPerm(editPermReplaced);
        }


        //明细
        //这个表单配置
        Object formConfigList = formItemVO.getProps().getOriForm();


        List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, formConfigList);
        for (FormItemVO itemVO : subItemList) {
            FormStrategyFactory.getStrategy(itemVO.getType()).handFormPerm(itemVO, formPerms, defaultPerm, editPermReplaced);
        }

        formItemVO.getProps().setOriForm(subItemList);
    }

    /**
     * 创建流程的时候 设置权限
     *
     * @param formItemVO
     * @param formPerms
     * @param defaultPerm
     */
    @Override
    public void handleFormPermAtCreateNode(FormItemVO formItemVO, Map<String, String> formPerms, String defaultPerm) {
        Object oriForm = formItemVO.getProps().getOriForm();
        List<FormItemVO> subFormItemVoList = JsonUtil.toList(FormItemVO.class, oriForm);
        for (FormItemVO itemVO : subFormItemVoList) {
            FormStrategyFactory.getStrategy(itemVO.getType()).handleFormPermAtCreateNode(itemVO, formPerms, defaultPerm);
        }
        formPerms.putIfAbsent(formItemVO.getId(), defaultPerm);

    }

    @Override
    public void handleFormBlankValue(FormItemVO formItemVO, Map<String, Object> variableMap) {
        String fid = formItemVO.getId();

        //明细
        //此处是所有的值
        List<Map<String, Object>> subVlueList = MapUtil.get(variableMap, fid, new cn.hutool.core.lang.TypeReference<List<Map<String, Object>>>() {
        }, new ArrayList<>());

        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<FormItemVO>> l = new ArrayList<>();
        for (Map<String, Object> map : subVlueList) {
            List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, oriForm);
            for (FormItemVO itemVO : subItemList) {
                FormStrategyFactory.getStrategy(itemVO.getType()).handleFormBlankValue(itemVO, map);
            }
            l.add(subItemList);


        }

        formItemVO.getProps().setValue(l);
    }

    /**
     * 从表单里获取表单值的map集合
     *
     * @param formItemVO
     * @return
     */
    @Override
    public Object getFormMapValue(FormItemVO formItemVO) {
        FormItemVO.Props props = formItemVO.getProps();
        Object value = props.getValue();

        List<List<FormItemVO>> vList = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });

        List<Map<String, Object>> list = new ArrayList<>();
        for (List<FormItemVO> formItemVOS : vList) {
            Map<String, Object> m = new HashMap<>();
            for (FormItemVO itemVO : formItemVOS) {
                Object formMapValue = FormStrategyFactory.getStrategy(itemVO.getType()).getFormMapValue(itemVO);
                m.put(itemVO.getId(), formMapValue);
            }
            list.add(m);
        }
        return list;
    }

    /**
     * 将表单配置抽离到map中
     * 原始配置 不包含表单数据
     *
     * @param formItemVO
     * @param formItemVOMap
     * @param formIdList    表单id集合
     */
    @Override
    public void putFormConfigToMap(FormItemVO formItemVO, Map<String, FormItemVO> formItemVOMap, List<String> formIdList) {
        formItemVOMap.put(formItemVO.getId(), formItemVO);
        formIdList.add(formItemVO.getId());


        Object oriForm = formItemVO.getProps().getOriForm();
        List<FormItemVO> subList = JsonUtil.toList(FormItemVO.class, oriForm);

        for (FormItemVO itemVO : subList) {
            FormStrategyFactory.getStrategy(itemVO.getType()).putFormConfigToMap(itemVO, formItemVOMap, formIdList);
        }

    }
}

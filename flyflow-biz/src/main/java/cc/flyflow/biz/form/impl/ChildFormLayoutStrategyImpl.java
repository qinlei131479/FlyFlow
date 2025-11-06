package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.entity.ProcessInstanceFormValueChangeRecord;
import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.utils.TableLayoutFormUtil;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.dto.FormChangeRecordDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.StrBuilder;
import cn.hutool.core.util.StrUtil;
import org.anyline.metadata.Column;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ChildFormLayoutStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.CHILD_FORM_LAYOUT.getValue());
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
            Column column = new Column(StrUtil.format("{}", formItemVO.getId()), "text", 0);
            column.setNullable(true);
            column.setComment(formItemVO.getName());
            list.add(column);
        }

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
    public R checkValue(Object value, FormItemVO formItemVO) {
        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<List<FormItemVO>>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });


        List<Map<String, Object>> valueMapList = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                new JsonUtil.TypeReference<List<Map<String, Object>>>() {
                });

        for (Map<String, Object> map : valueMapList) {

//只要有一个不为空 就是不为空
            for (List<List<FormItemVO>> formItemVOS : formList) {


                for (List<FormItemVO> itemVO : formItemVOS) {

                    for (FormItemVO vo : itemVO) {
                        Object o = map.get(vo.getId());
                        if (o == null || StrUtil.isBlankIfStr(o)) {
                            continue;
                        }
                        R r = FormStrategyFactory.getStrategy(vo.getType()).checkValue(o, vo);
                        if (!r.isOk()) {
                            return r;
                        }
                    }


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
        List<?> list = JsonUtil.toList(value);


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

        List<Map<Object, Object>> jsonArray = JsonUtil.parseArrayOfMap(JsonUtil.toJSONString(value));

        Object oriForm = formItemVO.getProps().getOriForm();


        List<List<Dict>> list = new ArrayList();

        for (Map map : jsonArray) {
            List<Dict> l = new ArrayList();
            List<FormItemVO> subItemList = new ArrayList<>();
            List<List<List<FormItemVO>>> listOri = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
            });
            for (List<List<FormItemVO>> lists : listOri) {
                for (List<FormItemVO> formItemVOS : lists) {
                    for (FormItemVO vo : formItemVOS) {
                        if (StrUtil.equals(vo.getType(), FormTypeEnum.EMPTY.getValue())) {
                            continue;
                        }
                        subItemList.add(vo);
                    }
                }
            }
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

        String format = StrUtil.format("<table style=\"width: 100%;\">" +
                "<tbody>" +
                "<tr>" +
                "{}" +
                "</tr>" +

                "{}</tbody>" +
                "</table>");

        List<FormItemVO> subItemList = new ArrayList<>();

        List<List<List<FormItemVO>>> listOri = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
        });
        for (List<List<FormItemVO>> lists : listOri) {
            for (List<FormItemVO> formItemVOS : lists) {
                for (FormItemVO vo : formItemVOS) {
                    if (StrUtil.equals(vo.getType(), FormTypeEnum.EMPTY.getValue())) {
                        continue;
                    }
                    subItemList.add(vo);
                }
            }
        }

        StrBuilder titleBuilder = new StrBuilder();
        {
            String f = StrUtil.format("<th colSpan=\"1\" rowSpan=\"1\" width=\"40px\">{}</th>", "编号");
            titleBuilder.append(f);
        }
        {
            String f = StrUtil.format("<th colSpan=\"1\" rowSpan=\"1\" width=\"auto\">{}</th>", "表单");
            titleBuilder.append(f);
        }


        StrBuilder contentStrBuilder = new StrBuilder();

        int idx = 1;
        for (List<Dict> dicts : list) {
            StrBuilder strBuilder = new StrBuilder();
            String format0 = StrUtil.format("<td colSpan=\"1\" rowSpan=\"1\" style=\"text-align:center\" width=\"auto\">{}</td>", idx++);
            strBuilder.append(format0);

            //构建显示表单
            StrBuilder trSb = new StrBuilder();
            for (List<List<FormItemVO>> lists : listOri) {
                StrBuilder tdSb = new StrBuilder();
                for (List<FormItemVO> formItemVOS : lists) {
                    StrBuilder innerSb = new StrBuilder();
                    int colspan = 1;
                    int rowspan = 1;
                    int colWidth = 10;
                    for (FormItemVO itemVO : formItemVOS) {
                        colspan = itemVO.getColSpan();
                        rowspan = itemVO.getRowSpan();
                        colWidth = itemVO.getProps().getColWidth();
                        if (StrUtil.equals(itemVO.getType(), FormTypeEnum.EMPTY.getValue())) {
                            innerSb.append("");
                        } else {
                            String id = itemVO.getId();
                            Dict d = dicts.stream().filter(w -> StrUtil.equals(w.getStr("formId"), id)).findFirst().orElse(null);
//                            innerSb.append(itemVO.getName()+":<br/>");
                            innerSb.append(StrUtil.format("<h5>{}：</h5>", itemVO.getName()));
//                            innerSb.append(d == null ? "" : d.getStr("formValueShow"));
                            innerSb.append(StrUtil.format("<div style=\"font-size:12px\">{}</div>", d == null ? "" : d.getStr("formValueShow")));
                        }


                    }
                    String formatTd = StrUtil.format("<td valign='top' style=\"width:{}%\" colspan={} rowspan={}>{}</td>", colWidth, colspan, rowspan, innerSb.toString());

                    tdSb.append(formatTd.toString());
                }
                String trFormat = StrUtil.format("<tr>{}</tr>", tdSb.toString());
                trSb.append(trFormat);
            }
            String formatInnerTable = StrUtil.format("<table style=\"width:100%\"><tbody>{}</tbody></table>", trSb.toString());

            String format1 = StrUtil.format("<td colSpan=1 rowSpan=1 width=\"auto\">{}</td>", formatInnerTable);
            strBuilder.append(format1);

            String formatTd = StrUtil.format("<tr>{}</tr>", strBuilder.toString());
            contentStrBuilder.append(formatTd);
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


        List<Map<String, Object>> mapList = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<Map<String, Object>>>() {
        });
        if (mapList == null) {
            return;
        }
        Object oriForm = formItemVO.getProps().getOriForm();

        for (Map<String, Object> map : mapList) {
            List<List<List<FormItemVO>>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                    new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                    });
            for (List<List<FormItemVO>> lists : formList) {
                for (List<FormItemVO> list : lists) {
                    for (FormItemVO itemVO : list) {
                        FormStrategyFactory.getStrategy(itemVO.getType()).buildTaskListFormShow(itemVO,
                                JsonUtil.toJSONString(map.get(itemVO.getId())), formValueShowList, permMap);
                    }
                }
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
        if (value == null) {
            return true;
        }

        List<List<Map<String, Object>>> valueMapList = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                new JsonUtil.TypeReference<List<List<Map<String, Object>>>>() {
                });

        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<List<FormItemVO>>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });

        boolean allBlank = true;

        int y = 0;
//只要有一个不为空 就是不为空
        for (List<List<FormItemVO>> formItemVOS : formList) {

            List<Map<String, Object>> mapList = valueMapList.get(y);

            int x = 0;
            for (List<FormItemVO> itemVO : formItemVOS) {
                Map<String, Object> map = mapList.get(x);
                for (FormItemVO vo : itemVO) {
                    FormStrategy strategy = FormStrategyFactory.getStrategy(vo.getType());
                    boolean blank = strategy.isBlank(map.get(vo.getId()),
                            vo, map);
                    if (!blank) {
                        allBlank = false;
                        break;
                    }
                }
                x++;

            }
            y++;
        }
        return allBlank;
    }

    /**
     * 是否包含动态表单
     *
     * @param formItemVO
     * @return
     */
    @Override
    public boolean containDynamicForm(FormItemVO formItemVO) {

        Object oriForm = formItemVO.getProps().getOriForm();


        List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
        for (List<List<FormItemVO>> formItemVOS : list) {
            for (List<FormItemVO> itemVO : formItemVOS) {

                for (FormItemVO vo : itemVO) {
                    boolean b = FormStrategyFactory.getStrategy(vo.getType()).containDynamicForm(vo);


                    if (b) {
                        return true;
                    }
                }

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
        Object oriForm = formItemVO.getProps().getOriForm();


        List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
        for (List<List<FormItemVO>> formItemVOS : list) {
            for (List<FormItemVO> itemVO : formItemVOS) {

                for (FormItemVO vo : itemVO) {
                    FormStrategyFactory.getStrategy(vo.getType()).handleDynamicParentFormId(vo, resultMap);


                }

            }
        }
    }

    /**
     * 处理表单的变更记录
     *
     * @param formItemVO
     * @param formValueChangeRecordList
     * @return
     */
    @Override
    public Map<String, List<FormChangeRecordDto>> handValueChangeRecord(FormItemVO formItemVO, List<ProcessInstanceFormValueChangeRecord> formValueChangeRecordList) {
        Map<String, List<FormChangeRecordDto>> formChangeRecordMap = new HashMap<>();

        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<List<FormItemVO>>> formItemVoList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
        for (List<List<FormItemVO>> formItemVOS : formItemVoList) {
            for (List<FormItemVO> itemVO : formItemVOS) {

                for (FormItemVO vo : itemVO) {
                    if (StrUtil.equals(vo.getType(), FormTypeEnum.EMPTY.getValue())) {
                        continue;
                    }

                    Map<String, List<FormChangeRecordDto>> stringListMap = FormStrategyFactory.getStrategy(vo.getType()).handValueChangeRecord(vo,
                            formValueChangeRecordList);
                    formChangeRecordMap.putAll(stringListMap);
                }


            }
        }
        return formChangeRecordMap;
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

        Object oriForm = formItemVOProps.getOriForm();

        List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
        for (List<List<FormItemVO>> formItemVOS : list) {
            for (List<FormItemVO> a : formItemVOS) {
                for (FormItemVO itemVO : a) {
                    String perm1 = MapUtil.getStr(formPerms, itemVO.getId(),
                            FlyFlowConstant.FormPermClass.EDIT);
                    itemVO.setPerm(perm1);
                    FormStrategyFactory.getStrategy(itemVO.getType()).handleStartNodeForm(itemVO, processParamMap, flowId,
                            processInstanceId, formPerms);
                }

            }
        }
        //保存原始表单
        formItemVOProps.setOriForm(list);

        List l = new ArrayList();
        l.add(list);
        formItemVOProps.setValue(l);


        if (StrUtil.isNotBlank(processInstanceId)) {
            //重新发起的
            List<List<Map<String, Object>>> subParamList = MapUtil.get(processParamMap, formItemVO.getId(),
                    new cn.hutool.core.lang.TypeReference<List<List<Map<String, Object>>>>() {
                    });

            List<List<List<List<FormItemVO>>>> l0 = new ArrayList<>();

            for (List<Map<String, Object>> maps : subParamList) {
                for (Map<String, Object> map : maps) {
                    List<List<List<FormItemVO>>> oriList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                            new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                            });
                    List<List<List<FormItemVO>>> l1 = new ArrayList<>();

                    for (List<List<FormItemVO>> formItemVOS : oriList) {
                        List<List<FormItemVO>> l2 = new ArrayList<>();

                        for (List<FormItemVO> a : formItemVOS) {
                            List<FormItemVO> l3 = new ArrayList<>();
                            for (FormItemVO itemVO : a) {
                                FormStrategyFactory.getStrategy(itemVO.getType()).handleFormBlankValue(itemVO, map);
                                l3.add(itemVO);
                            }
                            l2.add(l3);

                        }
                        l1.add(l2);
                    }


                    l0.add(l1);
                }
            }

            formItemVOProps.setValue(l0);
        }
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

        formItemVO.setPerm(StrUtil.isBlankIfStr(perm) ? defaultPerm : perm);
        if (StrUtil.isNotBlank(editPermReplaced) && StrUtil.equals(formItemVO.getPerm(),
                FlyFlowConstant.FormPermClass.EDIT)) {
            formItemVO.setPerm(editPermReplaced);
        }


        FormItemVO.Props formItemVOProps = formItemVO.getProps();

        Object oriForm = formItemVOProps.getOriForm();

        List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });


        for (List<List<FormItemVO>> formItemVOS : list) {
            for (List<FormItemVO> itemVO : formItemVOS) {
                for (FormItemVO vo : itemVO) {
                    FormStrategyFactory.getStrategy(vo.getType()).handFormPerm(vo,
                            formPerms,
                            defaultPerm,
                            editPermReplaced);
                }

            }
        }
        formItemVOProps.setOriForm(list);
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
        List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });

        for (List<List<FormItemVO>> formItemVOS : list) {
            for (List<FormItemVO> itemVO : formItemVOS) {
                for (FormItemVO vo : itemVO) {
                    FormStrategyFactory.getStrategy(vo.getType()).handleFormPermAtCreateNode(vo, formPerms,
                            defaultPerm);

                }

            }
        }
        formPerms.putIfAbsent(formItemVO.getId(), defaultPerm);

    }

    /**
     * 标记表单是否是空值
     *
     * @param formItemVO
     */
    @Override
    public void markFormIsBlank(FormItemVO formItemVO) {
        Object value = formItemVO.getProps().getValue();

        List<List<List<List<FormItemVO>>>> listsa = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<List<List<FormItemVO>>>>>() {
        });
        for (List<List<List<FormItemVO>>> lists : listsa) {
            for (List<List<FormItemVO>> list : lists) {
                for (List<FormItemVO> itemVO : list) {
                    for (FormItemVO vo : itemVO) {
                        FormStrategyFactory.getStrategy(vo.getType()).markFormIsBlank(vo);

                    }
                }
            }
        }

        formItemVO.getProps().setValue(listsa);


    }


    @Override
    public void handleFormBlankValue(FormItemVO formItemVO, Map<String, Object> variableMap) {

        String fid = formItemVO.getId();

        //明细
        //此处是所有的值
        List<Map<String, Object>> subVlueList = MapUtil.get(variableMap, fid, new cn.hutool.core.lang.TypeReference<List<Map<String, Object>>>() {
        }, new ArrayList<>());

        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<List<List<FormItemVO>>>> l = new ArrayList<>();
        for (Map<String, Object> map : subVlueList) {
            List<List<List<FormItemVO>>> subItemList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
            });
            for (List<List<FormItemVO>> lists : subItemList) {
                for (List<FormItemVO> list : lists) {
                    for (FormItemVO itemVO : list) {
                        FormStrategyFactory.getStrategy(itemVO.getType()).handleFormBlankValue(itemVO, map);

                    }
                }
            }


            l.add(subItemList);


        }

        formItemVO.getProps().setValue(l);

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

        Object oriForm = formItemVO.getProps().getOriForm();


        List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
        for (List<List<FormItemVO>> formItemVOS : list) {
            for (List<FormItemVO> itemVO : formItemVOS) {
                for (FormItemVO vo : itemVO) {

                    Map<String, Integer> formIndex = FormStrategyFactory.getStrategy(vo.getType()).getFormIndex(vo);

                    map.putAll(formIndex);
                }

            }
        }

        return map;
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

        List<List<List<List<FormItemVO>>>> vList = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                new JsonUtil.TypeReference<List<List<List<List<FormItemVO>>>>>() {
                });
        List<List<Map<String, Object>>> l = new ArrayList<>();

        for (List<List<List<FormItemVO>>> lists : vList) {
            List<Map<String, Object>> list = new ArrayList<>();

            for (List<List<FormItemVO>> l1 : lists) {
                Map<String, Object> m = new HashMap<>();

                for (List<FormItemVO> l2 : l1) {
                    for (FormItemVO itemVO : l2) {
                        Object formMapValue = FormStrategyFactory.getStrategy(itemVO.getType()).getFormMapValue(itemVO);
                        m.put(itemVO.getId(), formMapValue);
                    }
                }
                list.add(m);
            }
            l.add(list);
        }


        return l;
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
        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<List<FormItemVO>>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });

        for (List<List<FormItemVO>> formItemVOS : formList) {
            for (List<FormItemVO> itemVO : formItemVOS) {
                for (FormItemVO vo : itemVO) {
                    FormStrategyFactory.getStrategy(vo.getType()).putFormConfigToMap(vo, formItemVOMap, formIdList);
                }

            }
        }
    }

    /**
     * 初始化表单配置
     *
     * @param formItemVO
     */
    @Override
    public void initFormAtCreated(FormItemVO formItemVO) {
        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<List<FormItemVO>>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });


        int y = 0;
        for (List<List<FormItemVO>> lists : formList) {
            int x = 0;
            for (List<FormItemVO> list : lists) {
                for (FormItemVO itemVO : list) {
                    int tdWidth = TableLayoutFormUtil.getTdWidth(x, y, formItemVO);

                    FormItemVO.Props props = itemVO.getProps();
                    if (props == null) {

                        props = new FormItemVO.Props();
                    }
                    props.setColWidth(tdWidth);
                    itemVO.setProps(props);

                    FormStrategyFactory.getStrategy(itemVO.getType()).initFormAtCreated(itemVO);

                }
                x++;
            }
            y++;
        }
        formItemVO.getProps().setOriForm(formList);
    }
}

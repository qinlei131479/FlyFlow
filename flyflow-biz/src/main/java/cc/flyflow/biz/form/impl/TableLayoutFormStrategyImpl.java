package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.entity.ProcessInstanceFormValueChangeRecord;
import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.utils.TableLayoutFormUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.dto.FormChangeRecordDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.utils.JsonUtil;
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
public class TableLayoutFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.TABLE_LAYOUT.getValue());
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

        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<List<FormItemVO>>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
        List<Column> list = new ArrayList<>();

        for (List<List<FormItemVO>> formItemVOS : formList) {
            for (List<FormItemVO> itemVO : formItemVOS) {
                for (FormItemVO vo : itemVO) {
                    List<Column> dbDDLColumn = FormStrategyFactory.getStrategy(vo.getType()).getDbDDLColumn(vo);
                    list.addAll(dbDDLColumn);
                }

            }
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


        List<List<Map<String, Object>>> valueMapList = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                new JsonUtil.TypeReference<List<List<Map<String, Object>>>>() {
                });


        int y = 0;
//只要有一个不为空 就是不为空
        for (List<List<FormItemVO>> formItemVOS : formList) {

            List<Map<String, Object>> mapList = valueMapList.get(y);

            int x = 0;
            for (List<FormItemVO> itemVO : formItemVOS) {
                Map<String, Object> map = mapList.get(x);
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
                x++;

            }
            y++;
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

        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<List<FormItemVO>>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
        List<String> list = new ArrayList<>();

        for (List<List<FormItemVO>> formItemVOS : formList) {
            for (List<FormItemVO> itemVO : formItemVOS) {
                for (FormItemVO vo : itemVO) {
                    List<String> dbDDLColumn = FormStrategyFactory.getStrategy(vo.getType()).getDbInsertField(vo);
                    list.addAll(dbDDLColumn);
                }
            }

        }
        return list;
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


        return new ArrayList<>();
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
        List<List<Map<String, Object>>> mapList = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<Map<String, Object>>>>() {
        });

        Map<String, Object> map = new HashMap<>();
        for (List<Map<String, Object>> maps : mapList) {
            for (Map<String, Object> stringObjectMap : maps) {
                map.putAll(stringObjectMap);
            }
        }

        Object oriForm = formItemVO.getProps().getOriForm();

        List<Dict> dicts = new ArrayList();

        {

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
                dicts.add(formItem);

            }

        }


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
        return StrUtil.format("<table style=\"width:100%\"><tbody>{}</tbody></table>", trSb.toString());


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

        List<List<Map<String, Object>>> valueMapList = JsonUtil.parseObject(s,
                new JsonUtil.TypeReference<List<List<Map<String, Object>>>>() {
                });

        List<List<List<FormItemVO>>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });

        int y = 0;
//只要有一个不为空 就是不为空
        for (List<List<FormItemVO>> formItemVOS : formList) {

            List<Map<String, Object>> mapList = valueMapList.get(y);

            int x = 0;
            for (List<FormItemVO> itemVO : formItemVOS) {
                Map<String, Object> map = mapList.get(x);
                for (FormItemVO vo : itemVO) {
                    FormStrategyFactory.getStrategy(vo.getType()).buildTaskListFormShow(vo,
                            JsonUtil.toJSONString(map.get(vo.getId())), formValueShowList, permMap);
                }
                x++;

            }
            y++;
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
        formItemVOProps.setValue(list);
        //保存原始表单
        formItemVOProps.setOriForm(list);


        if (StrUtil.isNotBlank(processInstanceId)) {
            //重新发起的

            List<List<List<FormItemVO>>> l1 = new ArrayList<>();


            for (List<List<FormItemVO>> formItemVOS : list) {
                List<List<FormItemVO>> l2 = new ArrayList<>();

                for (List<FormItemVO> a : formItemVOS) {

                    List<FormItemVO> l3 = new ArrayList<>();
                    for (FormItemVO itemVO : a) {
                        FormStrategyFactory.getStrategy(itemVO.getType()).handleFormBlankValue(itemVO, processParamMap);
                        l3.add(itemVO);
                    }
                    l2.add(l3);

                }
                l1.add(l2);
            }


            formItemVOProps.setValue(l1);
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


        formItemVO.setPerm(FlyFlowConstant.FormPermClass.READ);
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

        List<List<List<FormItemVO>>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
        });
        for (List<List<FormItemVO>> list : lists) {
            for (List<FormItemVO> itemVO : list) {
                for (FormItemVO vo : itemVO) {
                    FormStrategyFactory.getStrategy(vo.getType()).markFormIsBlank(vo);

                }
            }
        }
        formItemVO.getProps().setValue(lists);


    }


    @Override
    public void handleFormBlankValue(FormItemVO formItemVO, Map<String, Object> variableMap) {


        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
        for (List<List<FormItemVO>> formItemVOS : list) {
            for (List<FormItemVO> itemVO : formItemVOS) {

                for (FormItemVO vo : itemVO) {
                    FormStrategyFactory.getStrategy(vo.getType()).handleFormBlankValue(vo, variableMap);

                }

            }
        }
        formItemVO.getProps().setValue(list);

    }

    /**
     * 设置表单值
     *
     * @param formItemVO
     * @param processParamMap
     */
    @Override
    public void handFormValue(FormItemVO formItemVO, Map<String, Object> processParamMap) {


        FormItemVO.Props formItemVOProps = formItemVO.getProps();

        Object oriForm = formItemVOProps.getOriForm();

        List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });


        for (List<List<FormItemVO>> formItemVOS : list) {
            for (List<FormItemVO> itemVO : formItemVOS) {
                for (FormItemVO vo : itemVO) {
                    FormStrategy strategy = FormStrategyFactory.getStrategy(vo.getType());
                    strategy.handFormValue(vo, processParamMap);
                }

            }
        }
        formItemVOProps.setValue(list);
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

        List<List<List<FormItemVO>>> vList = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });

        List<List<Map<String, Object>>> l = new ArrayList<>();
        for (List<List<FormItemVO>> lists : vList) {
            List<Map<String, Object>> list = new ArrayList<>();

            for (List<FormItemVO> formItemVOS : lists) {
                Map<String, Object> m = new HashMap<>();
                for (FormItemVO itemVO : formItemVOS) {
                    Object formMapValue = FormStrategyFactory.getStrategy(itemVO.getType()).getFormMapValue(itemVO);
                    m.put(itemVO.getId(), formMapValue);
                }
                list.add(m);
            }
            l.add(list);
        }

        return l;
    }

    /**
     * 数据表单抽取到集合中 这是为了在动态表单中获取最新的配置
     *
     * @param formItemVO
     * @param formItemVOMap
     */
    @Override
    public void putDataFormToMap(FormItemVO formItemVO, Map<String, FormItemVO> formItemVOMap) {
        FormItemVO.Props props = formItemVO.getProps();
        Object value = props.getValue();

        List<List<List<FormItemVO>>> vList = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
        for (List<List<FormItemVO>> lists : vList) {
            for (List<FormItemVO> formItemVOS : lists) {
                for (FormItemVO itemVO : formItemVOS) {
                    FormStrategyFactory.getStrategy(itemVO.getType()).putDataFormToMap(itemVO, formItemVOMap);
                }
            }
        }
        formItemVOMap.put(formItemVO.getId(), formItemVO);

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

        List<List<List<FormItemVO>>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(formItemVO.getProps().getOriForm()),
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

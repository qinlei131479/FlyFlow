package cc.flyflow.biz.form.impl;

import cc.flyflow.biz.entity.ProcessInstanceFormValueChangeRecord;
import cc.flyflow.biz.form.FormStrategy;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.dto.FormChangeRecordDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.utils.JsonUtil;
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
public class SpanLayoutFormStrategyImpl implements InitializingBean, FormStrategy {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FormTypeEnum.SPAN_LAYOUT.getValue());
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
        List<List<FormItemVO>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
        List<Column> list = new ArrayList<>();

        for (List<FormItemVO> formItemVOS : formList) {
            for (FormItemVO itemVO : formItemVOS) {
                List<Column> dbDDLColumn = FormStrategyFactory.getStrategy(itemVO.getType()).getDbDDLColumn(itemVO);
                list.addAll(dbDDLColumn);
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
        List<List<FormItemVO>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });

        List<Map<String, Object>> valueMapList = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                new JsonUtil.TypeReference<List<Map<String,
                        Object>>>() {
                });

        int x = 0;
        for (List<FormItemVO> formItemVOS : formList) {
            Map<String, Object> map = valueMapList.get(x);
            for (FormItemVO vo : formItemVOS) {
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
        List<List<FormItemVO>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
        List<String> list = new ArrayList<>();

        for (List<FormItemVO> formItemVOS : formList) {
            for (FormItemVO itemVO : formItemVOS) {
                List<String> dbDDLColumn = FormStrategyFactory.getStrategy(itemVO.getType()).getDbInsertField(itemVO);
                list.addAll(dbDDLColumn);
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
        List<List<FormItemVO>> listOri = JsonUtil.parseObject(JsonUtil.toJSONString(formItemVO.getProps().getOriForm()), new JsonUtil.TypeReference<List<List<FormItemVO>>>() {

        });
        List<Map<String, Object>> mapList = JsonUtil.parseObject(cc.flyflow.common.utils.JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<Map<String, Object>>>() {
        });

        Map<String, Object> map = new HashMap<>();

        for (Map<String, Object> stringObjectMap : mapList) {
            map.putAll(stringObjectMap);
        }


        List<Dict> dicts = new ArrayList();

        {

            List<FormItemVO> subItemList = new ArrayList<>();
            for (List<FormItemVO> lists : listOri) {
                subItemList.addAll(lists);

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


        //构建显示表单
        StrBuilder tdSb = new StrBuilder();
        for (List<FormItemVO> lists : listOri) {
            StrBuilder divBuilder = new StrBuilder();
            for (FormItemVO itemVO : lists) {
                StrBuilder innerSb = new StrBuilder();


                {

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
                String formatTd = StrUtil.format("<div>{}</div>", innerSb.toString());
                divBuilder.append(formatTd);

            }
            tdSb.append(StrUtil.format("<td border='0' style='border:0px !important' valign='top'>{}</td>",divBuilder.toString()));

        }
        return StrUtil.format("<table border='0' style=\"width:100%;border:none\"><tbody><tr style='border:0px !important'>{}</tr></tbody></table>", tdSb.toString());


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
        List<Map<String, Object>> valueMapList = JsonUtil.parseObject(s, new JsonUtil.TypeReference<List<Map<String,
                Object>>>() {
        });

        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<FormItemVO>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });


        int index = 0;
//只要有一个不为空 就是不为空
        for (List<FormItemVO> formItemVOS : formList) {

            Map<String, Object> map = valueMapList.get(index);

            for (FormItemVO itemVO : formItemVOS) {

                FormStrategyFactory.getStrategy(itemVO.getType()).buildTaskListFormShow(itemVO,
                        JsonUtil.toJSONString(map.get(itemVO.getId())), formValueShowList, permMap);


            }
            index++;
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

        List<Map<String, Object>> valueMapList = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<Map<String, Object>>>() {
        });

        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<FormItemVO>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });

        boolean allBlank = true;

        int index = 0;
//只要有一个不为空 就是不为空
        for (List<FormItemVO> formItemVOS : formList) {

            Map<String, Object> map = valueMapList.get(index);

            for (FormItemVO itemVO : formItemVOS) {
                FormStrategy strategy = FormStrategyFactory.getStrategy(itemVO.getType());
                boolean blank = strategy.isBlank(map.get(itemVO.getId()),
                        itemVO, map);
                if (!blank) {
                    allBlank = false;
                    break;
                }

            }
            index++;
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


        List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
        for (List<FormItemVO> formItemVOS : list) {
            for (FormItemVO itemVO : formItemVOS) {

                boolean b = FormStrategyFactory.getStrategy(itemVO.getType()).containDynamicForm(itemVO);


                if (b) {
                    return true;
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


        List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
        for (List<FormItemVO> formItemVOS : list) {
            for (FormItemVO itemVO : formItemVOS) {

                FormStrategyFactory.getStrategy(itemVO.getType()).handleDynamicParentFormId(itemVO, resultMap);


            }
        }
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


        List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
        for (List<FormItemVO> formItemVOS : list) {
            for (FormItemVO itemVO : formItemVOS) {

                Map<String, Integer> formIndex = FormStrategyFactory.getStrategy(itemVO.getType()).getFormIndex(itemVO);

                map.putAll(formIndex);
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
     * 数据表单抽取到集合中 这是为了在动态表单中获取最新的配置
     *
     * @param formItemVO
     * @param formItemVOMap
     */
    @Override
    public void putDataFormToMap(FormItemVO formItemVO, Map<String, FormItemVO> formItemVOMap) {
        FormItemVO.Props props = formItemVO.getProps();
        Object value = props.getValue();

        List<List<FormItemVO>> vList = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });

        for (List<FormItemVO> formItemVOS : vList) {

            for (FormItemVO itemVO : formItemVOS) {
                FormStrategyFactory.getStrategy(itemVO.getType()).putDataFormToMap(itemVO, formItemVOMap);

            }

        }
        formItemVOMap.put(formItemVO.getId(), formItemVO);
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
        List<List<FormItemVO>> formItemVoList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
        for (List<FormItemVO> formItemVOS : formItemVoList) {
            for (FormItemVO itemVO : formItemVOS) {
                if (StrUtil.equals(itemVO.getType(), FormTypeEnum.EMPTY.getValue())) {
                    continue;
                }

                Map<String, List<FormChangeRecordDto>> stringListMap = FormStrategyFactory.getStrategy(itemVO.getType()).handValueChangeRecord(itemVO,
                        formValueChangeRecordList);
                formChangeRecordMap.putAll(stringListMap);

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

        List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
        for (List<FormItemVO> formItemVOS : list) {
            for (FormItemVO itemVO : formItemVOS) {
                String perm1 = MapUtil.getStr(formPerms, itemVO.getId(),
                        FlyFlowConstant.FormPermClass.EDIT);
                itemVO.setPerm(perm1);
                FormStrategyFactory.getStrategy(itemVO.getType()).handleStartNodeForm(itemVO, processParamMap, flowId,
                        processInstanceId, formPerms);
            }
        }
        formItemVOProps.setValue(list);

        //保存原始表单
        formItemVOProps.setOriForm(list);


        if (StrUtil.isNotBlank(processInstanceId)) {
            //重新发起的

            List<List<FormItemVO>> l1 = new ArrayList<>();
            for (List<FormItemVO> formItemVOS : list) {
                List<FormItemVO> l2 = new ArrayList<>();

                for (FormItemVO itemVO : formItemVOS) {
                    FormStrategyFactory.getStrategy(itemVO.getType()).handleFormBlankValue(itemVO, processParamMap);
                    l2.add(itemVO);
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

        List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });


        for (List<FormItemVO> formItemVOS : list) {
            for (FormItemVO itemVO : formItemVOS) {
                FormStrategyFactory.getStrategy(itemVO.getType()).handFormPerm(itemVO,
                        formPerms,
                        defaultPerm,
                        editPermReplaced);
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
        List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });

        for (List<FormItemVO> itemVO : list) {
            for (FormItemVO vo : itemVO) {
                FormStrategyFactory.getStrategy(vo.getType()).handleFormPermAtCreateNode(vo, formPerms,
                        defaultPerm);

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

        List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
        });
        for (List<FormItemVO> list : lists) {
            for (FormItemVO itemVO : list) {
                FormStrategyFactory.getStrategy(itemVO.getType()).markFormIsBlank(itemVO);
            }
        }
        formItemVO.getProps().setValue(lists);


    }


    @Override
    public void handleFormBlankValue(FormItemVO formItemVO, Map<String, Object> variableMap) {


        Object oriForm = formItemVO.getProps().getOriForm();
        List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
        for (List<FormItemVO> formItemVOS : list) {
            for (FormItemVO itemVO : formItemVOS) {

                FormStrategyFactory.getStrategy(itemVO.getType()).handleFormBlankValue(itemVO, variableMap);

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

        List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });


        for (List<FormItemVO> formItemVOS : list) {
            for (FormItemVO itemVO : formItemVOS) {
                FormStrategy strategy = FormStrategyFactory.getStrategy(itemVO.getType());
                strategy.handFormValue(itemVO, processParamMap);
            }
        }
        formItemVOProps.setValue(list);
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
        List<List<FormItemVO>> formList = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });

        for (List<FormItemVO> formItemVOS : formList) {
            for (FormItemVO itemVO : formItemVOS) {
                FormStrategyFactory.getStrategy(itemVO.getType()).putFormConfigToMap(itemVO, formItemVOMap, formIdList);

            }
        }

    }
}

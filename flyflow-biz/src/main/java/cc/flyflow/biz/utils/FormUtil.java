package cc.flyflow.biz.utils;

import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.vo.DynamicFormIndexVo;
import cc.flyflow.inner.api.dto.CheckConditionMatchDto;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.FormTypeEnum;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.dto.flow.node.RootNode;
import cc.flyflow.outer.api.dto.form.FormItemVO;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.*;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.RedisKeyClass.DYNAMIC_CHANGE_PERM_KEY;

@Slf4j
public class FormUtil {
    /**
     * 在创建 流程的时候 检查表单配置
     *
     * @param formItemVOList1 新的表单
     * @param formItemVOList2
     * @return
     */
    public static R checkFormConfigAtCreate(List<FormItemVO> formItemVOList1, List<FormItemVO> formItemVOList2,
                                            int version) {
        Map<String, FormItemVO> formItemVOMap1 = new HashMap<>();
        List<String> formIdList1 = new ArrayList<>();
        for (FormItemVO formItemVO : formItemVOList1) {
            FormStrategyFactory.getStrategy(formItemVO.getType()).putFormConfigToMap(formItemVO, formItemVOMap1, formIdList1);
        }

        if (formItemVOMap1.size() != new HashSet<>(formIdList1).size()) {
            return R.fail("表单值有重复，请检查");
        }


        Map<String, FormItemVO> formItemVOMap2 = new HashMap<>();
        List<String> formIdList2 = new ArrayList<>();
        for (FormItemVO formItemVO : formItemVOList2) {
            FormStrategyFactory.getStrategy(formItemVO.getType()).putFormConfigToMap(formItemVO, formItemVOMap2,
                    formIdList2);
        }
        for (Map.Entry<String, FormItemVO> entry : formItemVOMap1.entrySet()) {
            FormItemVO formItemVO2 = formItemVOMap2.get(entry.getKey());
            if (formItemVO2 != null) {
                FormItemVO formItemVO = entry.getValue();
                if (!formItemVO2.getType().equals(formItemVO.getType())) {
                    return R.fail("表单：【{}】与V{}版本的表单：【{}】的id相同但类型不一致", formItemVO.getName(),
                            version, formItemVO2.getName());
                }
            }
        }
        return R.success();
    }

    /**
     * 获取流程的所有表单的唯一id
     *
     * @param formItemVOList
     * @return
     */
    public static String getFlowUniqueFormId(List<FormItemVO> formItemVOList) {

        StringBuilder sb = new StringBuilder();

        for (FormItemVO formItemVO : formItemVOList) {
            if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue())) {
                Object oriForm = formItemVO.getProps().getOriForm();
                List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, oriForm);
                for (FormItemVO itemVO : subItemList) {
                    sb.append(itemVO.getId());
                }
            } else if (formItemVO.getType().equals(FormTypeEnum.CHILD_FORM_LAYOUT.getValue())) {
                Object oriForm = formItemVO.getProps().getOriForm();
                List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                        });
                for (List<List<FormItemVO>> lists : list) {
                    for (List<FormItemVO> formItemVOS : lists) {
                        for (FormItemVO itemVO : formItemVOS) {
                            sb.append(itemVO.getId());

                        }
                    }
                }
            } else {
                sb.append(formItemVO.getId());
            }

        }
        return SecureUtil.md5(sb.toString());
    }

    private static void handMarkFormIndex(Map<String, Integer> formIdIndexMap, List<FormItemVO> formItemVOPcList) {
        for (FormItemVO formItemVO : formItemVOPcList) {
            formItemVO.setFormIndex(formIdIndexMap.get(formItemVO.getId()));

            if (formItemVO.getType().equals(FormTypeEnum.CARD_LAYOUT.getValue())) {
                Object oriForm = formItemVO.getProps().getOriForm();
                List<FormItemVO> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<FormItemVO>>() {
                        });

                handMarkFormIndex(formIdIndexMap, list);

                formItemVO.getProps().setOriForm(list);


            } else if (formItemVO.getType().equals(FormTypeEnum.SPAN_LAYOUT.getValue())) {
                Object oriForm = formItemVO.getProps().getOriForm();
                List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                        });
                for (List<FormItemVO> formItemVOS : list) {

                    handMarkFormIndex(formIdIndexMap, formItemVOS);

                }
                formItemVO.getProps().setOriForm(list);
            } else if (formItemVO.getType().equals(FormTypeEnum.TABLE_LAYOUT.getValue())) {
                Object oriForm = formItemVO.getProps().getOriForm();
                List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                        });
                for (List<List<FormItemVO>> formItemVOS : list) {
                    for (List<FormItemVO> itemVO : formItemVOS) {

                        handMarkFormIndex(formIdIndexMap, itemVO);
                    }
                }
                formItemVO.getProps().setOriForm(list);
            } else if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue())) {

                formItemVO.setFormIndex(formIdIndexMap.get(formItemVO.getId()) + 10000 - 1);


                Object oriForm = formItemVO.getProps().getOriForm();


                List<FormItemVO> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<FormItemVO>>() {
                        });
                for (FormItemVO itemVO : list) {
                    Integer formIndex = formIdIndexMap.get(StrUtil.format("{}$${}", formItemVO.getId(),
                            itemVO.getId()));
                    itemVO.setFormIndex(formIndex);
                }

                formItemVO.getProps().setOriForm(list);
            } else if (formItemVO.getType().equals(FormTypeEnum.CHILD_FORM_LAYOUT.getValue())) {

                formItemVO.setFormIndex(formIdIndexMap.get(formItemVO.getId()) + 10000 - 1);


                Object oriForm = formItemVO.getProps().getOriForm();

                List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                        });
                for (List<List<FormItemVO>> lists : list) {
                    for (List<FormItemVO> formItemVOS : lists) {
                        for (FormItemVO itemVO : formItemVOS) {
                            Integer formIndex = formIdIndexMap.get(StrUtil.format("{}##{}", formItemVO.getId(),
                                    itemVO.getId()));
                            itemVO.setFormIndex(formIndex);
                        }
                    }
                }
                formItemVO.getProps().setOriForm(list);
            } else {
                formItemVO.setFormIndex(formIdIndexMap.get(formItemVO.getId()));
            }
        }

    }

    /**
     * 表单表单顺序
     *
     * @param formItemVOList   表单集合--没有分栏等布局表单
     * @param formItemVOPcList 这是电脑端的
     */
    public static void calcIdIndexAndMarkFormIndex(List<FormItemVO> formItemVOList,
                                                   List<FormItemVO> formItemVOPcList) {
        int index = 0;
        Map<String, Integer> formIdIndexMap = new HashMap<>();
        for (FormItemVO formItemVO : formItemVOList) {
            //乘以10000 是为了给 layout表单让道
            int value = index * 10000;
            formIdIndexMap.put(formItemVO.getId(), value);
            formItemVO.setFormIndex(value);
            index++;

            //处理明细表单
            if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue())) {

                formItemVO.setFormIndex(value + 10000 - 1);


                Object oriForm = formItemVO.getProps().getOriForm();
                List<FormItemVO> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<FormItemVO>>() {
                        });
                int lIndex = 1;
                for (FormItemVO itemVO : list) {
                    itemVO.setFormIndex(value + lIndex);
                    formIdIndexMap.put(StrUtil.format("{}$${}", formItemVO.getId(), itemVO.getId()), value + lIndex);
                    lIndex++;
                }
                formItemVO.getProps().setOriForm(list);
            }
            if (formItemVO.getType().equals(FormTypeEnum.CHILD_FORM_LAYOUT.getValue())) {

                formItemVO.setFormIndex(value + 10000 - 1);


                Object oriForm = formItemVO.getProps().getOriForm();

                List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                        });

                int lIndex = 1;
                for (List<List<FormItemVO>> lists : list) {
                    for (List<FormItemVO> formItemVOS : lists) {
                        for (FormItemVO itemVO : formItemVOS) {
                            itemVO.setFormIndex(value + lIndex);
                            formIdIndexMap.put(StrUtil.format("{}##{}", formItemVO.getId(), itemVO.getId()), value + lIndex);
                            lIndex++;
                        }
                    }
                }

                formItemVO.getProps().setOriForm(list);
            }

        }
        handMarkFormIndex(formIdIndexMap, formItemVOPcList);
    }


    /**
     * 找到不一样的表单值的id
     *
     * @param formItemVOList 表单集合--pc端的
     * @param paramMap       新的参数
     * @param oldparamMap    就的参数
     * @return
     */
    public static DynamicFormIndexVo getDiffFormValueIndex(List<FormItemVO> formItemVOList,
                                                           Map<String, Object> paramMap,
                                                           Map<String, Object> oldparamMap) {
        for (FormItemVO formItemVO : formItemVOList) {
            if (formItemVO.getType().equals(FormTypeEnum.CARD_LAYOUT.getValue())) {
                Object value = formItemVO.getProps().getValue();
                List<FormItemVO> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<FormItemVO>>() {
                });

                DynamicFormIndexVo diffFormValueIndex = getDiffFormValueIndex(lists, paramMap, oldparamMap);
                if (diffFormValueIndex.getFormIndex() >= 0) {
                    return diffFormValueIndex;
                }


            } else if (formItemVO.getType().equals(FormTypeEnum.SPAN_LAYOUT.getValue())) {
                Object value = formItemVO.getProps().getValue();
                List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
                for (List<FormItemVO> list : lists) {
                    DynamicFormIndexVo diffFormValueIndex = getDiffFormValueIndex(list, paramMap, oldparamMap);
                    if (diffFormValueIndex.getFormIndex() >= 0) {
                        return diffFormValueIndex;
                    }
                }
            } else if (formItemVO.getType().equals(FormTypeEnum.TABLE_LAYOUT.getValue())) {
                Object value = formItemVO.getProps().getValue();
                List<List<List<FormItemVO>>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
                for (List<List<FormItemVO>> list : lists) {

                    for (List<FormItemVO> a : list) {

                        DynamicFormIndexVo diffFormValueIndex = getDiffFormValueIndex(a, paramMap, oldparamMap);
                        if (diffFormValueIndex.getFormIndex() >= 0) {
                            return diffFormValueIndex;
                        }

                    }
                }
            } else if (!formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue()) && !formItemVO.getType().equals(FormTypeEnum.CHILD_FORM_LAYOUT.getValue())) {
                //普通表单
                boolean sameValue = FormStrategyFactory.getStrategy(formItemVO.getType()).isSameValue(paramMap.get(formItemVO.getId()), oldparamMap.get(formItemVO.getId()));
                if (!sameValue) {

                    return new DynamicFormIndexVo(formItemVO.getFormIndex(), null, formItemVO.getId(), null);

                }
            } else if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue())) {
                //明细表单
                Object value = formItemVO.getProps().getValue();
                List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });

                //明细表单的值转成数组
                Object newObj = paramMap.get(formItemVO.getId());
                List<Map<String, Object>> paramListNew = JsonUtil.parseObject(JsonUtil.toJSONString(newObj), new JsonUtil.TypeReference<List<Map<String, Object>>>() {
                });
                Object oldObj = oldparamMap.get(formItemVO.getId());
                List<Map<String, Object>> paramListOld = JsonUtil.parseObject(JsonUtil.toJSONString(oldObj),
                        new JsonUtil.TypeReference<List<Map<String, Object>>>() {
                        });

                if (paramListOld.size() != paramListNew.size()) {
                    return new DynamicFormIndexVo(formItemVO.getFormIndex(), null, formItemVO.getId(), null);
                }

                int index = 0;
                for (List<FormItemVO> list : lists) {
                    //新增了一行
                    if (index + 1 > paramListOld.size()) {
//                        return formItemVO.getFormIndex();

                        return new DynamicFormIndexVo(formItemVO.getFormIndex(), null, formItemVO.getId(), null);

                    }

                    Map<String, Object> map = paramListNew.get(index);
                    Map<String, Object> mapOld = paramListOld.get(index);
                    for (FormItemVO itemVO : list) {
                        boolean sameValue = FormStrategyFactory.getStrategy(itemVO.getType()).isSameValue(map.get(itemVO.getId()), mapOld.get(itemVO.getId()));
                        if (!sameValue) {

                            log.info("明细表单值不一致，索引：{} 新值：{} 旧值：{} ", index, map.get(itemVO.getId()),
                                    mapOld.get(itemVO.getId()));

                            return new DynamicFormIndexVo(itemVO.getFormIndex(), index, itemVO.getId(), formItemVO.getId());


                        }
                    }
                    index++;
                }
            } else if (formItemVO.getType().equals(FormTypeEnum.CHILD_FORM_LAYOUT.getValue())) {
                //明细表单
                Object value = formItemVO.getProps().getValue();
                List<List<List<List<FormItemVO>>>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<List<List<FormItemVO>>>>>() {
                });


                //明细表单的值转成数组
                Object newObj = paramMap.get(formItemVO.getId());
                List<Map<String, Object>> paramListNew = JsonUtil.parseObject(JsonUtil.toJSONString(newObj), new JsonUtil.TypeReference<List<Map<String, Object>>>() {
                });
                Object oldObj = oldparamMap.get(formItemVO.getId());
                List<Map<String, Object>> paramListOld = JsonUtil.parseObject(JsonUtil.toJSONString(oldObj),
                        new JsonUtil.TypeReference<List<Map<String, Object>>>() {
                        });

                if (paramListOld.size() != paramListNew.size()) {
                    return new DynamicFormIndexVo(formItemVO.getFormIndex(), null, formItemVO.getId(), null);
                }

                int index = 0;
                for (List<List<List<FormItemVO>>> list1 : lists) {
                    //新增了一行
                    if (index + 1 > paramListOld.size()) {
//                        return formItemVO.getFormIndex();

                        return new DynamicFormIndexVo(formItemVO.getFormIndex(), null, formItemVO.getId(), null);

                    }
                    Map<String, Object> map = paramListNew.get(index);
                    Map<String, Object> mapOld = paramListOld.get(index);
                    for (List<List<FormItemVO>> list2 : list1) {
                        for (List<FormItemVO> list3 : list2) {
                            for (FormItemVO itemVO : list3) {
                                boolean sameValue = FormStrategyFactory.getStrategy(itemVO.getType()).isSameValue(map.get(itemVO.getId()), mapOld.get(itemVO.getId()));
                                if (!sameValue) {

                                    log.info("子表单值不一致，索引：{} 新值：{} 旧值：{} ", index, map.get(itemVO.getId()),
                                            mapOld.get(itemVO.getId()));

                                    return new DynamicFormIndexVo(itemVO.getFormIndex(), index, itemVO.getId(), formItemVO.getId());


                                }
                            }
                        }
                    }
                    index++;

                }

            } else {
                throw new RuntimeException("表单类型错误");
            }
        }
        return new DynamicFormIndexVo(-1, null, null, null);
    }

    /**
     * 处理动态表单数据
     *
     * @param formItemVO
     * @param processInstanceId
     * @param paramMap          变量集合
     * @param afterFormIndex    表单顺序索引  这是为了某个表单只能被上面的表单影响
     * @param randomId
     */
    public static void handPageDynamicFormData(FormItemVO formItemVO, String processInstanceId,
                                               Map<String, Object> paramMap, int afterFormIndex,
                                               Integer layoutFormIndex, String randomId, Map<String, String> formPerms) {


        if (formItemVO.getType().equals(FormTypeEnum.CARD_LAYOUT.getValue())) {
            Object value = formItemVO.getProps().getValue();
            List<FormItemVO> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<FormItemVO>>() {
            });

            for (FormItemVO itemVO : lists) {
                handPageDynamicFormData(itemVO, processInstanceId, paramMap, afterFormIndex, layoutFormIndex,
                        randomId, formPerms);
            }

            formItemVO.getProps().setValue(lists);
            return;
        }
        if (formItemVO.getType().equals(FormTypeEnum.SPAN_LAYOUT.getValue())) {
            Object value = formItemVO.getProps().getValue();
            List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
            });
            for (List<FormItemVO> list : lists) {
                for (FormItemVO itemVO : list) {
                    handPageDynamicFormData(itemVO, processInstanceId, paramMap, afterFormIndex, layoutFormIndex,
                            randomId, formPerms);
                }
            }
            formItemVO.getProps().setValue(lists);
            return;
        }
        if (formItemVO.getType().equals(FormTypeEnum.TABLE_LAYOUT.getValue())) {
            Object value = formItemVO.getProps().getValue();
            List<List<List<FormItemVO>>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
            });
            for (List<List<FormItemVO>> list : lists) {
                for (List<FormItemVO> itemVO : list) {
                    for (FormItemVO vo : itemVO) {
                        handPageDynamicFormData(vo, processInstanceId, paramMap, afterFormIndex, layoutFormIndex,
                                randomId, formPerms);

                    }
                }
            }
            formItemVO.getProps().setValue(lists);
            return;
        }

        //不是变化的表单
        if (formItemVO.getFormIndex() != null && formItemVO.getFormIndex() <= afterFormIndex) {
            return;
        }


        if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue())) {
            List<FormItemVO.DynamicFormConfig> layoutDynamicConfigList = formItemVO.getDynamicFormConfig();

            if (CollUtil.isNotEmpty(layoutDynamicConfigList)) {

                handleDynamicConfigData(formItemVO, processInstanceId, paramMap, layoutDynamicConfigList, randomId, formPerms);

            }
            //
            Object value = formItemVO.getProps().getValue();
            List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                    new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                    });


            //明细表单的值转成数组
            Object newObj = paramMap.get(formItemVO.getId());
            List<Map<String, Object>> paramListNew = JsonUtil.parseObject(JsonUtil.toJSONString(newObj), new JsonUtil.TypeReference<List<Map<String, Object>>>() {
            });


            int index = -1;
            for (List<FormItemVO> list : lists) {
                index++;


                if (layoutFormIndex != null) {
                    if (index != layoutFormIndex) {
                        continue;
                    }
                }
                Map<String, Object> map = paramListNew.get(index);
                for (FormItemVO itemVO : list) {
                    paramMap.put(StrUtil.format("{}$${}", formItemVO.getId(), itemVO.getId()), map.get(itemVO.getId()));
                    handPageDynamicFormData(itemVO, processInstanceId, paramMap, afterFormIndex, layoutFormIndex,
                            randomId, formPerms);
                }
            }
            formItemVO.getProps().setValue(lists);


        }

        if (formItemVO.getType().equals(FormTypeEnum.CHILD_FORM_LAYOUT.getValue())) {
            List<FormItemVO.DynamicFormConfig> layoutDynamicConfigList = formItemVO.getDynamicFormConfig();

            if (CollUtil.isNotEmpty(layoutDynamicConfigList)) {

                handleDynamicConfigData(formItemVO, processInstanceId, paramMap, layoutDynamicConfigList, randomId, formPerms);

            }
            //
            Object value = formItemVO.getProps().getValue();
            List<List<List<List<FormItemVO>>>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                    new JsonUtil.TypeReference<List<List<List<List<FormItemVO>>>>>() {
                    });


            //明细表单的值转成数组
            Object newObj = paramMap.get(formItemVO.getId());
            List<Map<String, Object>> paramListNew = JsonUtil.parseObject(JsonUtil.toJSONString(newObj), new JsonUtil.TypeReference<List<Map<String, Object>>>() {
            });


            int index = -1;
            for (List<List<List<FormItemVO>>> list : lists) {
                index++;
                if (layoutFormIndex != null) {
                    if (index != layoutFormIndex) {
                        continue;
                    }
                }
                Map<String, Object> map = paramListNew.get(index);

                for (List<List<FormItemVO>> l1 : list) {
                    for (List<FormItemVO> l2 : l1) {
                        for (FormItemVO itemVO : l2) {
                            paramMap.put(StrUtil.format("{}##{}", formItemVO.getId(), itemVO.getId()), map.get(itemVO.getId()));
                            handPageDynamicFormData(itemVO, processInstanceId, paramMap, afterFormIndex, layoutFormIndex,
                                    randomId, formPerms);
                        }
                    }
                }
            }

            formItemVO.getProps().setValue(lists);


        }

        {
            List<FormItemVO.DynamicFormConfig> dynamicFormConfig1 = formItemVO.getDynamicFormConfig();
            if (CollUtil.isEmpty(dynamicFormConfig1)) {
                return;
            }

            handleDynamicConfigData(formItemVO, processInstanceId, paramMap, dynamicFormConfig1, randomId, formPerms);

        }

        FormStrategyFactory.getStrategy(formItemVO.getType()).markFormIsBlank(formItemVO);

    }

    /**
     * 处理远程动态表单数据
     *
     * @param formItemVOList   表单列表
     * @param resultConfigList 配置项
     * @param jsonObject       返回值
     */
    public static void handleRemoteUrlDynamicFormData(List<FormItemVO> formItemVOList,
                                                      List<HttpSettingData> resultConfigList,
                                                      Map<Object, Object> jsonObject) {
        for (FormItemVO formItemVO : formItemVOList) {

            //卡片表单
            if (formItemVO.getType().equals(FormTypeEnum.CARD_LAYOUT.getValue())) {
                Object value = formItemVO.getProps().getValue();
                List<FormItemVO> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<FormItemVO>>() {
                });

                handleRemoteUrlDynamicFormData(lists, resultConfigList, jsonObject);

                formItemVO.getProps().setValue(lists);
                return;
            }
            //分栏表单
            if (formItemVO.getType().equals(FormTypeEnum.SPAN_LAYOUT.getValue())) {
                Object value = formItemVO.getProps().getValue();
                List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
                for (List<FormItemVO> list : lists) {
                    handleRemoteUrlDynamicFormData(list, resultConfigList, jsonObject);
                }
                formItemVO.getProps().setValue(lists);
                return;
            }
            if (formItemVO.getType().equals(FormTypeEnum.TABLE_LAYOUT.getValue())) {
                Object value = formItemVO.getProps().getValue();
                List<List<List<FormItemVO>>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
                for (List<List<FormItemVO>> list : lists) {
                    for (List<FormItemVO> formItemVOS : list) {
                        handleRemoteUrlDynamicFormData(formItemVOS, resultConfigList, jsonObject);
                    }
                }
                formItemVO.getProps().setValue(lists);
                return;
            }
            if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue())) {
                //明细表单布局
                Object value = formItemVO.getProps().getValue();
                List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                        new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                        });
                formItemVO.getProps().setValue(lists);
            }

            if (formItemVO.getType().equals(FormTypeEnum.CHILD_FORM_LAYOUT.getValue())) {
                //明细表单布局
                Object value = formItemVO.getProps().getValue();
                List<List<List<List<FormItemVO>>>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                        new JsonUtil.TypeReference<List<List<List<List<FormItemVO>>>>>() {
                        });
                formItemVO.getProps().setValue(lists);
            }
            //设置禁止单选多选等再次远程加载
            formItemVO.getProps().setReloadRemoteDataFlag(-1L);

            for (HttpSettingData httpSettingData : resultConfigList) {
                if (!StrUtil.equals(httpSettingData.getValue(), formItemVO.getId())) {
                    continue;
                }
                String field = httpSettingData.getField();

                BeanPath beanPath = new BeanPath(field);
                Object o = beanPath.get(jsonObject);
                //没有返回值
                if (o == null) {
                    continue;
                }
                String contentConfig = httpSettingData.getContentConfig();

//                handleDynamicFormFinalValue(formItemVO,null,null,null,null,contentConfig);

                if (StrUtil.equalsAny(contentConfig, "perm", "required")) {
                    ReflectUtil.setFieldValue(formItemVO, contentConfig, o);
                } else {
                    ReflectUtil.setFieldValue(formItemVO.getProps(), contentConfig, o);
                }
            }

            FormStrategyFactory.getStrategy(formItemVO.getType()).markFormIsBlank(formItemVO);


        }

    }


    public static void handleDynamicConfigData(FormItemVO formItemVO, String processInstanceId,
                                               Map<String, Object> paramMap,
                                               List<FormItemVO.DynamicFormConfig> dynamicFormConfig1,
                                               String randomId, Map<String, String> formPerms) {
        //默认标记不需要重新加载数据
        formItemVO.getProps().setReloadRemoteDataFlag(-1L);
        //处理条件是否匹配
        for (FormItemVO.DynamicFormConfig formConfig : dynamicFormConfig1) {
            if (formConfig.getCondition() == null || CollUtil.isEmpty(formConfig.getCondition().getConditionList())) {
                continue;
            }
            CheckConditionMatchDto conditionMatchDto = new CheckConditionMatchDto();
            conditionMatchDto.setNode(formConfig.getCondition());

            Map<String, Object> p = new HashMap<>();
            if (StrUtil.isNotBlank(processInstanceId)) {
                //先处理流程变量
                Map<String, Object> data = CoreHttpUtil.queryProcessInstanceVariables(processInstanceId).getData();
                p.putAll(data);
            } else {
                String userId = cc.flyflow.inner.api.utils.UserUtil.getCurrentUserId();
                UserDto user = ApiStrategyFactory.getStrategy().getUser(userId, null);
                NodeUser rootUser = NodeUser.builder().id(userId).name(user.getName()).type(NodeUserTypeEnum.USER.getValue()).build();
                paramMap.put(FlyFlowConstant.VariableKey.STARTER_USER, CollUtil.newArrayList(rootUser));

            }
            //再存储实时变量
            p.putAll(paramMap);


            conditionMatchDto.setParamMap(p);

            Boolean match = CoreHttpUtil.checkConditionMatch(conditionMatchDto).getData();
            if (match) {
                List<FormItemVO.DynamicFormConfig.FormConfig> list = formConfig.getList();
                for (FormItemVO.DynamicFormConfig.FormConfig config : list) {


                    handleDynamicFormFinalValue(formItemVO, processInstanceId, paramMap, randomId, formPerms, config);
                }

                break;
            }

        }
    }

    /**
     * 处理动态表单 最终值
     *
     * @param formItemVO
     * @param processInstanceId
     * @param paramMap
     * @param randomId
     * @param formPerms
     * @param config
     */
    private static void handleDynamicFormFinalValue(FormItemVO formItemVO, String processInstanceId, Map<String, Object> paramMap, String randomId, Map<String, String> formPerms, FormItemVO.DynamicFormConfig.FormConfig config) {
        Object value = config.getValue();
        Boolean from = config.getFrom();
        //默认就是固定值
        if (from == null) {
            from = true;
        }

        String contentConfig = config.getContentConfig();
        if (StrUtil.equalsAny(contentConfig, "perm")) {
            log.info("{}={} 表单值：{}", contentConfig, value, JsonUtil.toJSONString(paramMap));

            if (StrUtil.equals(Convert.toStr(value), FlyFlowConstant.FormPermClass.DEFAULT)) {
                //设置为节点配置的表单的默认权限

                if (formPerms != null) {
                    String str = MapUtil.getStr(formPerms, formItemVO.getId());
                    if (StrUtil.isNotBlank(str)) {
                        ReflectUtil.setFieldValue(formItemVO, contentConfig, str);
                        //如果是切换到了默认权限 则要删除存储到redis的数据
                        StringRedisTemplate stringRedisTemplate = SpringUtil.getBean(StringRedisTemplate.class);
                        stringRedisTemplate.opsForHash().delete(StrUtil.format(DYNAMIC_CHANGE_PERM_KEY,
                                        StrUtil.blankToDefault(processInstanceId, randomId)),
                                formItemVO.getId());


                    }
                }


            } else {
                ReflectUtil.setFieldValue(formItemVO, contentConfig, value);

                //要存下来 后面详情会用到权限处理
                StringRedisTemplate stringRedisTemplate = SpringUtil.getBean(StringRedisTemplate.class);
                stringRedisTemplate.opsForHash().put(StrUtil.format(DYNAMIC_CHANGE_PERM_KEY,
                                StrUtil.blankToDefault(processInstanceId, randomId)),
                        formItemVO.getId(), value);
            }


        } else if (StrUtil.equalsAny(contentConfig, "required")) {
            log.info("{}={} 表单值：{}", contentConfig, value, JsonUtil.toJSONString(paramMap));
            ReflectUtil.setFieldValue(formItemVO, contentConfig, value);

        } else if (StrUtil.equalsAny(contentConfig, "clearData")) {
            //清空数据

            Object blankValue = FormStrategyFactory.getStrategy(formItemVO.getType()).getBlankValue(formItemVO);

            ReflectUtil.setFieldValue(formItemVO.getProps(), "value", blankValue);

        } else if (StrUtil.equalsAny(contentConfig, "reloadRemoteData")) {
            //重新加载数据 比如单选 多选 远程加载
            //先清空数据
            Object blankValue = FormStrategyFactory.getStrategy(formItemVO.getType()).getBlankValue(formItemVO);
            ReflectUtil.setFieldValue(formItemVO.getProps(), "value", blankValue);
            //然后标记需要重新加载数据
            ReflectUtil.setFieldValue(formItemVO.getProps(), "reloadRemoteDataFlag", System.currentTimeMillis());

        } else {
            if (from) {
                //固定值
                ReflectUtil.setFieldValue(formItemVO.getProps(), contentConfig, value);
            } else {
                //来自其他表单
                ReflectUtil.setFieldValue(formItemVO.getProps(), contentConfig, paramMap.get(value));

            }
        }
    }

    /**
     * 计算每个表单变化因为受影响的表单id 即上方的表单id
     * 谁会影响当前表单
     *
     * @param formItemVOList
     * @return
     */
    public static Map<String, List<String>> getDynamicFormRelatedFormIdList(List<FormItemVO> formItemVOList) {
        Map<String, List<String>> resultMap = new HashMap<>();
        for (FormItemVO formItemVO : formItemVOList) {
            FormStrategyFactory.getStrategy(formItemVO.getType()).handleDynamicParentFormId(formItemVO, resultMap);
        }
        return resultMap;
    }

    /**
     * 是否包含动态表单
     *
     * @param rootNode
     * @param formItemVOList
     * @return
     */
    public static boolean containDynamicFormConfig(RootNode rootNode, List<FormItemVO> formItemVOList) {
        Boolean dynamic = false;

        HttpSetting dynamicFormConfig = rootNode.getDynamicFormConfig();
        if (dynamicFormConfig == null || dynamicFormConfig.getEnable() == null ||
                !dynamicFormConfig.getEnable() || StrUtil.isBlank(dynamicFormConfig.getUrl())) {

            //没有配置远程动态表单

            //查看本地是否配置了
            for (FormItemVO formItemVO : formItemVOList) {
                boolean b = FormStrategyFactory.getStrategy(formItemVO.getType()).containDynamicForm(formItemVO);
                if (b) {
                    dynamic = true;
                    break;
                }
            }
        } else {
            dynamic = true;
        }

        return dynamic;
    }

    /**
     * 是否包含远程动态表单
     *
     * @param rootNode
     * @return
     */
    public static boolean containRemoteDynamicFormConfig(RootNode rootNode) {

        HttpSetting dynamicFormConfig = rootNode.getDynamicFormConfig();
        if (dynamicFormConfig == null || dynamicFormConfig.getEnable() == null ||
                !dynamicFormConfig.getEnable() || StrUtil.isBlank(dynamicFormConfig.getUrl())) {

            return false;

        } else {
            return true;
        }

    }

}

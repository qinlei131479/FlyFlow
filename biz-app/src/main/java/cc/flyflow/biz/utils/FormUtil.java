package cc.flyflow.biz.utils;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.biz.vo.DynamicFormIndexVo;
import cc.flyflow.common.constants.*;
import cc.flyflow.common.dto.CheckConditionMatchDto;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.HttpSettingData;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.SelectValue;
import cc.flyflow.common.dto.third.DictDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNode;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class FormUtil {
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
            } else {
                sb.append(formItemVO.getId());
            }

        }
        return SecureUtil.md5(sb.toString());
    }

    /**
     * 处理选择框的选项
     *
     * @param formItemVO
     */
    public static void handSelectOptions(FormItemVO formItemVO, Map<String, Object> processParamMap, String flowId,
                                         String processInstanceId) {

        FormItemVO.Props formItemVOProps = formItemVO.getProps();
        Integer dataFrom = formItemVOProps.getDataFrom();
        //远程加载的
        if (dataFrom != null && dataFrom == SelectFormOptionsDataFromEnum.REMOTE.getValue().intValue()) {
            //处理默认值
            String s = HttpUtil.flowExtenstionHttpRequest(formItemVOProps.getRemoteConfig(), processParamMap, flowId, processInstanceId,
                    null, null, null, TenantUtil.get(),
                    null, null);
            List<Object> list = JsonUtil.parseArray(s, Object.class);


            formItemVOProps.setOptions(list);
        }
        //字典类型的
        if (dataFrom != null && dataFrom == SelectFormOptionsDataFromEnum.DICT.getValue().intValue()) {
            //字典类型
            String dictType = formItemVOProps.getDictType();

            List<DictDto> dictDtos = ApiStrategyFactory.getStrategy().queryDictList(null, dictType);

            if (StrUtil.equals(formItemVO.getType(), FormTypeEnum.CASCADE.getValue())) {
                //级联

                List<TreeNode<String>> nodeList = CollUtil.newArrayList();
                for (DictDto dictDto : dictDtos) {
                    nodeList.add(new TreeNode<>(dictDto.getValue(), dictDto.getParentValue(), dictDto.getName(),
                            dictDto.getSort()));
                }
                //配置
                TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
// 自定义属性名 都要默认值的
                treeNodeConfig.setWeightKey("sort");
                treeNodeConfig.setIdKey("key");
                treeNodeConfig.setNameKey("label");
                treeNodeConfig.setChildrenKey("children");
// 0表示最顶层的id是0
                List<Tree<String>> treeList = TreeUtil.build(nodeList, FlyFlowConstant.Organization.DICT_TREE_ROOT_ID, treeNodeConfig,
                        (treeNode,
                         tree) -> {
                            tree.setId(treeNode.getId());
                            tree.setParentId(treeNode.getParentId());
                            tree.setWeight(treeNode.getWeight());
                            tree.setName(treeNode.getName());
                        });
                formItemVOProps.setOptions(treeList);
            } else {
                //单选多选
                List<SelectValue> selectValueList = new ArrayList<>();
                for (DictDto dictDto : dictDtos) {
                    if (dictDto.getStatus() != StatusEnum.ENABLE.getValue().intValue()) {
                        continue;
                    }
                    SelectValue selectValue = new SelectValue();
                    selectValue.setKey(dictDto.getValue());
                    selectValue.setValue(dictDto.getName());


                    selectValueList.add(selectValue);
                }
                formItemVOProps.setOptions(selectValueList);
            }


        }
    }


    /**
     * 表单表单顺序
     *
     * @param formItemVOList   表单集合--没有分栏的
     * @param formItemVOPcList 这是电脑端的
     */
    public static void handMarkFormIndex(List<FormItemVO> formItemVOList, List<FormItemVO> formItemVOPcList) {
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

                formItemVO.setFormIndex(value+10000-1);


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

        }
        for (FormItemVO formItemVO : formItemVOPcList) {
            formItemVO.setFormIndex(formIdIndexMap.get(formItemVO.getId()));

            if (formItemVO.getType().equals(FormTypeEnum.ARRANGEMENT.getValue())) {
                Object oriForm = formItemVO.getProps().getOriForm();
                List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                        });
                for (List<FormItemVO> formItemVOS : list) {
                    for (FormItemVO itemVO : formItemVOS) {
                        itemVO.setFormIndex(formIdIndexMap.get(itemVO.getId()));
                    }
                }
                formItemVO.getProps().setOriForm(list);
            } else if (formItemVO.getType().equals(FormTypeEnum.TABLE.getValue())) {
                Object oriForm = formItemVO.getProps().getOriForm();
                List<List<List<FormItemVO>>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                        });
                for (List<List<FormItemVO>> formItemVOS : list) {
                    for (List<FormItemVO> itemVO : formItemVOS) {
                        for (FormItemVO vo : itemVO) {
                            vo.setFormIndex(formIdIndexMap.get(vo.getId()));

                        }
                    }
                }
                formItemVO.getProps().setOriForm(list);
            } else if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue())) {

                formItemVO.setFormIndex(formIdIndexMap.get(formItemVO.getId())+10000-1);


                Object oriForm = formItemVO.getProps().getOriForm();


                List<FormItemVO> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                        new JsonUtil.TypeReference<List<FormItemVO>>() {
                        });
                for (FormItemVO itemVO : list) {
                    itemVO.setFormIndex(formIdIndexMap.get(StrUtil.format("{}$${}", formItemVO.getId(),
                            itemVO.getId())));
                }

                formItemVO.getProps().setOriForm(list);
            } else {
                formItemVO.setFormIndex(formIdIndexMap.get(formItemVO.getId()));
            }
        }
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
            if (formItemVO.getType().equals(FormTypeEnum.ARRANGEMENT.getValue())) {
                Object value = formItemVO.getProps().getValue();
                List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
                for (List<FormItemVO> list : lists) {
                    for (FormItemVO itemVO : list) {
                        boolean sameValue = FormStrategyFactory.getStrategy(itemVO.getType()).isSameValue(paramMap.get(itemVO.getId()), oldparamMap.get(itemVO.getId()));
                        if (!sameValue) {
//                            return itemVO.getFormIndex();
                           return new DynamicFormIndexVo(itemVO.getFormIndex(),null,itemVO.getId(),null);
                        }
                    }
                }
            } else         if (formItemVO.getType().equals(FormTypeEnum.TABLE.getValue())) {
                Object value = formItemVO.getProps().getValue();
                List<List<List<FormItemVO>>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
                });
                for (List<List<FormItemVO>> list : lists) {
                    for (List<FormItemVO> a : list) {
                        for (FormItemVO itemVO : a) {
                            boolean sameValue = FormStrategyFactory.getStrategy(itemVO.getType()).isSameValue(paramMap.get(itemVO.getId()), oldparamMap.get(itemVO.getId()));
                            if (!sameValue) {
//                                return itemVO.getFormIndex();
                                return new DynamicFormIndexVo(itemVO.getFormIndex(),null,itemVO.getId(),null);


                            }
                        }

                    }
                }
            } else if (!formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue())) {
                boolean sameValue = FormStrategyFactory.getStrategy(formItemVO.getType()).isSameValue(paramMap.get(formItemVO.getId()), oldparamMap.get(formItemVO.getId()));
                if (!sameValue) {

                    return new DynamicFormIndexVo(formItemVO.getFormIndex(),null,formItemVO.getId(),null);

                }
            } else {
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

                if(paramListOld.size()!=paramListNew.size()){
                    return new DynamicFormIndexVo(formItemVO.getFormIndex(),null,formItemVO.getId(),null);
                }

                int index = 0;
                for (List<FormItemVO> list : lists) {
                    //新增了一行
                    if (index + 1 > paramListOld.size()) {
//                        return formItemVO.getFormIndex();

                        return new DynamicFormIndexVo(formItemVO.getFormIndex(),null,formItemVO.getId(),null);

                    }

                    Map<String, Object> map = paramListNew.get(index);
                    Map<String, Object> mapOld = paramListOld.get(index);
                    for (FormItemVO itemVO : list) {
                        boolean sameValue = FormStrategyFactory.getStrategy(itemVO.getType()).isSameValue(map.get(itemVO.getId()), mapOld.get(itemVO.getId()));
                        if (!sameValue) {

                            log.info("明细表单值不一致，索引：{} 新值：{} 旧值：{} ",index,map.get(itemVO.getId()),
                                    mapOld.get(itemVO.getId()));

                            return new DynamicFormIndexVo(itemVO.getFormIndex(),index,itemVO.getId(),formItemVO.getId());


                        }
                    }
                    index++;
                }
            }
        }
        return new DynamicFormIndexVo(-1,null,null,null);
    }

    /**
     * 处理动态表单数据
     *
     * @param formItemVO
     * @param processInstanceId
     * @param paramMap          变量集合
     * @param afterFormIndex    表单顺序索引  这是为了某个表单只能被上面的表单影响
     */
    public static void handPageDynamicFormData(FormItemVO formItemVO, String processInstanceId,
                                               Map<String, Object> paramMap, int afterFormIndex,Integer layoutFormIndex) {


        if (formItemVO.getType().equals(FormTypeEnum.ARRANGEMENT.getValue())) {
            Object value = formItemVO.getProps().getValue();
            List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
            });
            for (List<FormItemVO> list : lists) {
                for (FormItemVO itemVO : list) {
                    handPageDynamicFormData(itemVO, processInstanceId, paramMap, afterFormIndex,layoutFormIndex);
                }
            }
            formItemVO.getProps().setValue(lists);
            return;
        }
        if (formItemVO.getType().equals(FormTypeEnum.TABLE.getValue())) {
            Object value = formItemVO.getProps().getValue();
            List<List<List<FormItemVO>>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<List<FormItemVO>>>>() {
            });
            for (List<List<FormItemVO>> list : lists) {
                for (List<FormItemVO> itemVO : list) {
                    for (FormItemVO vo : itemVO) {
                        handPageDynamicFormData(vo, processInstanceId, paramMap, afterFormIndex,layoutFormIndex);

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
            //
            Object value = formItemVO.getProps().getValue();
            List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                    new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                    });


            //明细表单的值转成数组
            Object newObj = paramMap.get(formItemVO.getId());
            List<Map<String, Object>> paramListNew = JsonUtil.parseObject(JsonUtil.toJSONString(newObj), new JsonUtil.TypeReference<List<Map<String, Object>>>() {
            });


            int index=-1;
            for (List<FormItemVO> list : lists) {
                index++;



                if(layoutFormIndex!=null) {
                    if (index != layoutFormIndex) {
                        continue;
                    }
                }
                Map<String, Object> map = paramListNew.get(index);
                for (FormItemVO itemVO : list) {
                    paramMap.put(StrUtil.format("{}$${}",formItemVO.getId(),itemVO.getId()),map.get(itemVO.getId()));
                    handPageDynamicFormData(itemVO, processInstanceId, paramMap, afterFormIndex,layoutFormIndex);
                }
            }
            formItemVO.getProps().setValue(lists);


        }

        {
            List<FormItemVO.DynamicFormConfig> dynamicFormConfig1 = formItemVO.getDynamicFormConfig();
            if (CollUtil.isEmpty(dynamicFormConfig1)) {
                return;
            }

            handlyDynamicConfigData(formItemVO, processInstanceId, paramMap, dynamicFormConfig1);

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

            //分栏表单
            if (formItemVO.getType().equals(FormTypeEnum.ARRANGEMENT.getValue())) {
                Object value = formItemVO.getProps().getValue();
                List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                });
                for (List<FormItemVO> list : lists) {
                    handleRemoteUrlDynamicFormData(list, resultConfigList, jsonObject);
                }
                formItemVO.getProps().setValue(lists);
                return;
            }
            if (formItemVO.getType().equals(FormTypeEnum.TABLE.getValue())) {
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
                if (StrUtil.equalsAny(contentConfig, "perm", "required")) {
                    ReflectUtil.setFieldValue(formItemVO, contentConfig, o);
                } else {
                    ReflectUtil.setFieldValue(formItemVO.getProps(), contentConfig, o);
                }
            }

            FormStrategyFactory.getStrategy(formItemVO.getType()).markFormIsBlank(formItemVO);


        }

    }


    public static void handlyDynamicConfigData(FormItemVO formItemVO, String processInstanceId,
                                               Map<String, Object> paramMap, List<FormItemVO.DynamicFormConfig> dynamicFormConfig1) {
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
                Map<String, Object> data = CoreHttpUtil.queryExecutionVariables(processInstanceId).getData();
                p.putAll(data);
            } else {
                String userId = UserUtil.getCurrentUserId();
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


                    Object value = config.getValue();
                    Boolean from = config.getFrom();
                    //默认就是固定值
                    if (from == null) {
                        from = true;
                    }


                    String contentConfig = config.getContentConfig();
                    if (StrUtil.equalsAny(contentConfig, "perm", "required")) {
                        ReflectUtil.setFieldValue(formItemVO, contentConfig, value);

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
            }

        }
    }


}

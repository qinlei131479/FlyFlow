package cc.flyflow.biz.utils;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.common.constants.*;
import cc.flyflow.common.dto.CheckConditionMatchDto;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.SelectValue;
import cc.flyflow.common.dto.third.DictDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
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

//        if (!StrUtil.equals(formItemVO.getPerm(), FlyFlowConstant.FormPermClass.EDIT)) {
//            return;
//        }
        FormItemVO.Props formItemVOProps = formItemVO.getProps();
        Integer dataFrom = formItemVOProps.getDataFrom();
        if (dataFrom != null && dataFrom == SelectFormOptionsDataFromEnum.REMOTE.getValue().intValue()) {
            //处理默认值
            String s = HttpUtil.flowExtenstionHttpRequest(formItemVOProps.getRemoteConfig(), processParamMap, flowId, processInstanceId,
                    null, null, null, TenantUtil.get(),
                    null, null);
            List<SelectValue> selectValueList = JsonUtil.parseArray(s, SelectValue.class);


            formItemVOProps.setOptions(selectValueList);
        }
        if (dataFrom != null && dataFrom == SelectFormOptionsDataFromEnum.DICT.getValue().intValue()) {
            //字典类型
            String dictType = formItemVOProps.getDictType();

            List<DictDto> dictDtos = ApiStrategyFactory.getStrategy().queryDictList(null, dictType);
            List<SelectValue> selectValueList =new ArrayList<>();
            for (DictDto dictDto : dictDtos) {
                if(dictDto.getStatus()!= StatusEnum.ENABLE.getValue().intValue()){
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
            formIdIndexMap.put(formItemVO.getId(), index);
            formItemVO.setFormIndex(index);
            index++;
        }
        for (FormItemVO formItemVO : formItemVOPcList) {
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
    public static Integer getDiffFormValueIndex(List<FormItemVO> formItemVOList, Map<String, Object> paramMap,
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
                            return itemVO.getFormIndex();
                        }
                    }
                }
            } else if (!formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue())) {
                boolean sameValue = FormStrategyFactory.getStrategy(formItemVO.getType()).isSameValue(paramMap.get(formItemVO.getId()), oldparamMap.get(formItemVO.getId()));
                if (!sameValue) {
                    return formItemVO.getFormIndex();
                }
            }
        }
        return -1;
    }

    public static void handPageDynamicFormData(FormItemVO formItemVO, String processInstanceId,
                                               Map<String, Object> paramMap, int afterFormIndex) {


        if (formItemVO.getType().equals(FormTypeEnum.ARRANGEMENT.getValue())) {
            Object value = formItemVO.getProps().getValue();
            List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value), new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
            });
            for (List<FormItemVO> list : lists) {
                for (FormItemVO itemVO : list) {
                    handPageDynamicFormData(itemVO, processInstanceId, paramMap, afterFormIndex);
                }
            }
            formItemVO.getProps().setValue(lists);
            return;
        }

        //不是变化的表单
        if (formItemVO.getFormIndex() != null && formItemVO.getFormIndex() <= afterFormIndex) {
            return;
        }

        List<FormItemVO.DynamicFormConfig> dynamicFormConfig1 = formItemVO.getDynamicFormConfig();
        if (CollUtil.isEmpty(dynamicFormConfig1)) {
            return;
        }

        handlyDynamicConfigData(formItemVO, processInstanceId, paramMap, dynamicFormConfig1);

        if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getValue())) {
            //
            Object value = formItemVO.getProps().getValue();
            List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                    new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                    });
            formItemVO.getProps().setValue(lists);
        }

        FormStrategyFactory.getStrategy(formItemVO.getType()).markFormIsBlank(formItemVO);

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

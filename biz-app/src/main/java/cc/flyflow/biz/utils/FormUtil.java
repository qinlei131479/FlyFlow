package cc.flyflow.biz.utils;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.form.FormStrategyFactory;
import cc.flyflow.common.constants.FormTypeEnum;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.constants.SelectFormOptionsDataFromEnum;
import cc.flyflow.common.dto.CheckConditionMatchDto;
import cc.flyflow.common.dto.flow.FormItemVO;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.SelectValue;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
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
            if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getType())) {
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
        if (!StrUtil.equalsAny(formItemVO.getType(), FormTypeEnum.SINGLE_SELECT.getType(),
                FormTypeEnum.MULTI_SELECT.getType())) {
            return;
        }
        if (!StrUtil.equals(formItemVO.getPerm(), ProcessInstanceConstant.FormPermClass.EDIT)) {
            return;
        }
        FormItemVO.Props formItemVOProps = formItemVO.getProps();
        Integer dataFrom = formItemVOProps.getDataFrom();
        if (dataFrom != null && dataFrom == SelectFormOptionsDataFromEnum.REMOTE.getValue().intValue()) {
            //处理默认值
            String s = HttpUtil.flowExtenstionHttpRequest(formItemVOProps.getRemoteConfig(), processParamMap, flowId, processInstanceId,
                    null, null, null, TenantUtil.get()
            );
            List<SelectValue> selectValueList = JsonUtil.parseArray(s, SelectValue.class);


            formItemVOProps.setOptions(selectValueList);
        }
    }

    /**
     * 处理空值
     *
     * @param formItemVO
     * @param value
     */
    public static void handDefaultNullValue(FormItemVO formItemVO, Object value) {

        Object o = FormStrategyFactory.getStrategy(formItemVO.getType()).handleBlankValue(value);

        formItemVO.getProps().setValue(o);


    }

    /**
     * 处理分栏布局表单
     *
     * @param formItemVO
     * @param value      分栏布局的表单值
     * @param formPerms  所有权限
     */
    public static void handArrangementForm(FormItemVO formItemVO, Map<String, Object> paramMap,
                                           Map<String, String> formPerms,
                                           String editPermReplaced) {
        if (formItemVO.getType().equals(FormTypeEnum.ARRANGEMENT.getType())) {
            formItemVO.setPerm(ProcessInstanceConstant.FormPermClass.READ);
            FormItemVO.Props formItemVOProps = formItemVO.getProps();

            Object oriForm = formItemVOProps.getOriForm();

            List<List<FormItemVO>> list = JsonUtil.parseObject(JsonUtil.toJSONString(oriForm),
                    new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                    });


            for (List<FormItemVO> formItemVOS : list) {
                for (FormItemVO itemVO : formItemVOS) {
                    if (StrUtil.equals(itemVO.getType(), FormTypeEnum.EMPTY.getType())) {
                        //空表单不处理
                        continue;
                    }

                    FormUtil.handFormPerm(itemVO, formPerms, ProcessInstanceConstant.FormPermClass.READ,
                            editPermReplaced
                    );
                    itemVO.getProps().setValue(paramMap.get(itemVO.getId()));


                }
            }
            formItemVOProps.setValue(list);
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
            if (formItemVO.getType().equals(FormTypeEnum.ARRANGEMENT.getType())) {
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
            if (formItemVO.getType().equals(FormTypeEnum.ARRANGEMENT.getType())) {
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
            } else if (!formItemVO.getType().equals(FormTypeEnum.LAYOUT.getType())) {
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

        log.info("变化的表单序号：{}",afterFormIndex);

        if (formItemVO.getType().equals(FormTypeEnum.ARRANGEMENT.getType())) {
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

        if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getType())) {
            //
            Object value = formItemVO.getProps().getValue();
            List<List<FormItemVO>> lists = JsonUtil.parseObject(JsonUtil.toJSONString(value),
                    new JsonUtil.TypeReference<List<List<FormItemVO>>>() {
                    });
            formItemVO.getProps().setValue(lists);
        }

        //处理值
        FormUtil.handFormMarkBlank(formItemVO);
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
                String userId = StpUtil.getLoginIdAsString();
                UserDto user = ApiStrategyFactory.getStrategy().getUser(userId);
                NodeUser rootUser = NodeUser.builder().id(userId).name(user.getName()).type(NodeUserTypeEnum.USER.getKey()).build();
                paramMap.put(ProcessInstanceConstant.VariableKey.STARTER_USER, CollUtil.newArrayList(rootUser));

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


    /**
     * 处理标记是否是空值
     *
     * @param formItemVO
     */
    public static void handFormMarkBlank(FormItemVO formItemVO) {
        Object value = formItemVO.getProps().getValue();

        if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getType())) {


            List<List<FormItemVO>> list = (List<List<FormItemVO>>) value;
            for (List<FormItemVO> formItemVOS : list) {

                for (FormItemVO itemVO : formItemVOS) {

                    //非只读的 不处理
                    if (!ProcessInstanceConstant.FormPermClass.READ.equals(itemVO.getPerm())) {
                        continue;
                    }

                    boolean blank1 = FormStrategyFactory.getStrategy(itemVO.getType()).isBlank(itemVO.getProps().getValue()
                            , itemVO, null);

                    itemVO.getProps().setIsBlank(blank1);

                }
            }

        } else if (ProcessInstanceConstant.FormPermClass.READ.equals(formItemVO.getPerm())) {
            boolean blank = FormStrategyFactory.getStrategy(formItemVO.getType()).isBlank(value, formItemVO, null);
            //非只读的 不处理
            formItemVO.getProps().setIsBlank(blank);

        }
    }

    /**
     * 处理表单值和选项
     *
     * @param formItemVO
     * @param variableMap
     * @param flowId
     * @param processInstanceId
     */
    public static void handFormValueAndOptions(FormItemVO formItemVO, Map<String, Object> variableMap, String flowId,
                                               String processInstanceId) {

        String fid = formItemVO.getId();
        if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getType())) {
            //明细
            //此处是所有的值
            List<Map<String, Object>> subVlueList = MapUtil.get(variableMap, fid, new cn.hutool.core.lang.TypeReference<List<Map<String, Object>>>() {
            }, new ArrayList<>());

            Object oriForm = formItemVO.getProps().getOriForm();
            List<List<FormItemVO>> l = new ArrayList<>();
            for (Map<String, Object> map : subVlueList) {
                List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, oriForm);
                for (FormItemVO itemVO : subItemList) {
                    Object value1 = map.get(itemVO.getId());


                    FormUtil.handDefaultNullValue(itemVO, value1);
                    //处理单选多选选项
                    FormUtil.handSelectOptions(itemVO, variableMap, flowId, processInstanceId);


                }
                l.add(subItemList);


            }

            formItemVO.getProps().setValue(l);
        } else {
            Object value = variableMap.get(fid);
            FormUtil.handDefaultNullValue(formItemVO, value);
            //处理单选多选选项
            FormUtil.handSelectOptions(formItemVO, variableMap, flowId, processInstanceId);

        }

    }

    /**
     * 处理表单权限
     *
     * @param formItemVO
     * @param formPerms
     * @param defaultPerm      空气权限替换的
     * @param editPermReplaced 如果是可编辑的 替换的权限
     */
    public static void handFormPerm(FormItemVO formItemVO, Map<String, String> formPerms, String defaultPerm, String editPermReplaced
    ) {
        String fid = formItemVO.getId();
        String perm = formPerms.get(fid);
        formItemVO.setPerm(StrUtil.isBlankIfStr(perm) ? defaultPerm : perm);
        if (StrUtil.isNotBlank(editPermReplaced) && StrUtil.equals(formItemVO.getPerm(),
                ProcessInstanceConstant.FormPermClass.EDIT)) {
            formItemVO.setPerm(editPermReplaced);
        }


        if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getType())) {
            //明细
            //这个表单配置
            Object formConfigList = formItemVO.getProps().getOriForm();


            List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, formConfigList);
            for (FormItemVO itemVO : subItemList) {


                String permSub = formPerms.get(itemVO.getId());
                itemVO.setPerm(permSub);

                if (StrUtil.isBlank(permSub)) {
                    itemVO.setPerm(defaultPerm);


                }

                if (StrUtil.isNotBlank(editPermReplaced) && StrUtil.equals(itemVO.getPerm(),
                        ProcessInstanceConstant.FormPermClass.EDIT)) {
                    itemVO.setPerm(editPermReplaced);
                }


            }

            formItemVO.getProps().setOriForm(subItemList);

        }
    }

}

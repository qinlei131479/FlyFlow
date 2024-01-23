package com.cxygzl.biz.utils;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import com.cxygzl.biz.form.FormStrategyFactory;
import com.cxygzl.common.constants.FormTypeEnum;
import com.cxygzl.common.constants.ProcessInstanceConstant;
import com.cxygzl.common.constants.SelectFormOptionsDataFromEnum;
import com.cxygzl.common.dto.flow.FormItemVO;
import com.cxygzl.common.dto.flow.SelectValue;
import com.cxygzl.common.utils.HttpUtil;
import com.cxygzl.common.utils.JsonUtil;
import com.cxygzl.common.utils.TenantUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
                Object value = formItemVO.getProps().getValue();
                List<FormItemVO> subItemList = com.cxygzl.common.utils.JsonUtil.toList(FormItemVO.class, value);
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
     * 处理标记是否是空值
     * @param formItemVO
     */
    public static void handFormMarkBlank(FormItemVO formItemVO){
        Object value = formItemVO.getProps().getValue();

        if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getType())) {


            List<List<FormItemVO>> list= (List<List<FormItemVO>>) value;
            for (List<FormItemVO> formItemVOS : list) {

                for (FormItemVO itemVO : formItemVOS) {

                    //非只读的 不处理
                    if(!ProcessInstanceConstant.FormPermClass.READ.equals(itemVO.getPerm())){
                        continue;
                    }

                    boolean blank1 = FormStrategyFactory.getStrategy(itemVO.getType()).isBlank(itemVO.getProps().getValue()
                            , itemVO);

                        itemVO.getProps().setIsBlank(blank1);

                }
            }

        }else if(ProcessInstanceConstant.FormPermClass.READ.equals(formItemVO.getPerm())){
            boolean blank = FormStrategyFactory.getStrategy(formItemVO.getType()).isBlank(value, formItemVO);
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

            Object value = formItemVO.getProps().getValue();
            List<List<FormItemVO>> l = new ArrayList<>();
            for (Map<String, Object> map : subVlueList) {
                List<FormItemVO> subItemList = JsonUtil.toList(FormItemVO.class, value);
                for (FormItemVO itemVO : subItemList) {
                    Object value1 = map.get(itemVO.getId());


                    FormUtil.handDefaultNullValue(itemVO, value1);
                    //处理单选多选选项
                    FormUtil.handSelectOptions(itemVO, variableMap, flowId, processInstanceId);


                }
                l.add(subItemList);


            }
            formItemVO.getProps().setOriForm(JsonUtil.toList(FormItemVO.class, value));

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
            Object formConfigList = formItemVO.getProps().getValue();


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

            formItemVO.getProps().setValue(subItemList);

        }
    }

}

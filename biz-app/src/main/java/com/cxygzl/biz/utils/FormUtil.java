package com.cxygzl.biz.utils;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import com.cxygzl.common.dto.flow.FormItemVO;
import com.cxygzl.common.constants.FormTypeEnum;

import java.util.List;

public class FormUtil {
    /**
     * 获取流程的所有表单的唯一id
     * @param formItemVOList
     * @return
     */
    public static String getFlowUniqueFormId(List<FormItemVO> formItemVOList) {

        StringBuilder sb = new StringBuilder();

        for (FormItemVO formItemVO : formItemVOList) {
            if (formItemVO.getType().equals(FormTypeEnum.LAYOUT.getType())) {
                Object value = formItemVO.getProps().getValue();
                List<FormItemVO> subItemList = Convert.toList(FormItemVO.class, value);
                for (FormItemVO itemVO : subItemList) {
                    sb.append(itemVO.getId());
                }
            }else {
                sb.append(formItemVO.getId());
            }

        }
        return SecureUtil.md5(sb.toString());
    }

    /**
     * 处理空值
     *
     * @param formItemVO
     * @param value
     */
    public static void handDefaultNullValue(FormItemVO formItemVO, Object value) {

        formItemVO.getProps().setValue(value);

        if (formItemVO.getType().equals(FormTypeEnum.NUMBER.getType())
                ||
                formItemVO.getType().equals(FormTypeEnum.MONEY.getType())
                ||
                formItemVO.getType().equals(FormTypeEnum.FORMULA.getType())
        ) {
            if (StrUtil.isBlankIfStr(value)) {
                formItemVO.getProps().setValue(null);

            }
        }

        if (formItemVO.getType().equals(FormTypeEnum.SCORE.getType())

        ) {
            if (StrUtil.isBlankIfStr(value)) {
                formItemVO.getProps().setValue(0);
            }
        }

    }

}

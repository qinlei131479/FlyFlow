package com.cxygzl.common.constants;

import lombok.Getter;

/**
 * 印章类型
 */
@Getter
public enum SealTypeEnum implements IBaseEnum<String> {

    COMPANY( "公章","company"),
    PERSON( "个人章","person"),
    DATE( "日期","date"),
    SIGN( "签字","sign"),

    ;



    SealTypeEnum(String label, String value) {
        this.label = label;
        this.value = value;
    }

    private String label;
    private String value;


}

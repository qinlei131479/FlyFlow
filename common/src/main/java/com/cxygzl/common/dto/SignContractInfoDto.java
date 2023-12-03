package com.cxygzl.common.dto;

import lombok.Data;

import java.util.Date;

@Data
public class SignContractInfoDto {

    private String url;

    private Boolean result;

    private Date finishTime;

}

package com.cxygzl.common.dto;

import com.cxygzl.common.dto.flow.Node;
import lombok.Data;

import java.util.Map;

@Data
public class CheckConditionMatchDto {

    private Node node;

    private Map<String,Object> paramMap;

}

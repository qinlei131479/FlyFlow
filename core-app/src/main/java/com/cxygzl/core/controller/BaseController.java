package com.cxygzl.core.controller;

import com.cxygzl.common.dto.CheckConditionMatchDto;
import com.cxygzl.common.dto.R;
import com.cxygzl.core.expression.condition.NodeExpressionResultStrategyFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("base")
public class BaseController {

    @PostMapping("/checkConditionMatch")
    public R<Boolean> checkConditionMatch(@RequestBody CheckConditionMatchDto checkConditionMatchDto){
        boolean match = NodeExpressionResultStrategyFactory.handle(checkConditionMatchDto.getNode(),
                checkConditionMatchDto.getParamMap());
        return R.success(match);
    }

}

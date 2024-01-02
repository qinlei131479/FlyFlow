package com.cxygzl.core.controller;

import com.cxygzl.common.dto.CheckConditionMatchDto;
import com.cxygzl.common.dto.R;
import com.cxygzl.common.utils.TenantUtil;
import com.cxygzl.core.expression.condition.NodeExpressionResultStrategyFactory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 基础接口
 */
@Api(value = "base", tags = {"基础接口"})
@RestController
@RequestMapping("base")
public class BaseController {
    /**
     * 检查条件是否满足
     * @param checkConditionMatchDto
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "body", dataType = "CheckConditionMatchDto", name = "checkConditionMatchDto", value = "", required = true)
    })
    @ApiOperation(value = "检查条件是否满足", notes = "检查条件是否满足", httpMethod = "POST")
    @PostMapping("/checkConditionMatch")
    public R<Boolean> checkConditionMatch(@RequestBody CheckConditionMatchDto checkConditionMatchDto){
        boolean match = NodeExpressionResultStrategyFactory.handle(checkConditionMatchDto.getNode(),
                checkConditionMatchDto.getParamMap(), TenantUtil.get());
        return R.success(match);
    }

}

package cc.flyflow.core.controller;

import cc.flyflow.common.dto.CheckConditionMatchDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.core.expression.condition.NodeExpressionResultStrategyFactory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 基础接口
 */
@Api(value = "base", tags = {"基础接口"})
@RestController("coreBaseController")
@RequestMapping("core/base")
@Slf4j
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

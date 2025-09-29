package cc.flyflow.core.service.impl;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.core.expression.condition.NodeExpressionResultStrategyFactory;
import cc.flyflow.inner.api.api.core.BaseApi;
import cc.flyflow.inner.api.dto.CheckConditionMatchDto;
import org.springframework.stereotype.Service;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/5/7 22:55
 */
@Service("coreBaseService")
public class BaseServiceImpl implements BaseApi {
    /**
     * 检查条件是否满足
     *
     * @param checkConditionMatchDto
     * @return
     */
    @Override
    public R<Boolean> checkConditionMatch(CheckConditionMatchDto checkConditionMatchDto, String  tenantId) {
        boolean match = NodeExpressionResultStrategyFactory.handle(checkConditionMatchDto.getNode(),
                checkConditionMatchDto.getParamMap(), tenantId);
        return R.success(match);
    }
}

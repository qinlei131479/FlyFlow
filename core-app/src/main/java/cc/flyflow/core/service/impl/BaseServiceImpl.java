package cc.flyflow.core.service.impl;

import cc.flyflow.common.dto.CheckConditionMatchDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.service.core.IBaseService;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.core.expression.condition.NodeExpressionResultStrategyFactory;
import org.springframework.stereotype.Service;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/5/7 22:55
 */
@Service("coreBaseService")
public class BaseServiceImpl implements IBaseService {
    /**
     * 检查条件是否满足
     *
     * @param checkConditionMatchDto
     * @return
     */
    @Override
    public R<Boolean> checkConditionMatch(CheckConditionMatchDto checkConditionMatchDto,String  tenantId) {
        boolean match = NodeExpressionResultStrategyFactory.handle(checkConditionMatchDto.getNode(),
                checkConditionMatchDto.getParamMap(), tenantId);
        return R.success(match);
    }
}

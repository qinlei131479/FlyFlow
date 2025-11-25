package cc.flyflow.inner.api.api.core;

import cc.flyflow.inner.api.dto.CheckConditionMatchDto;
import cc.flyflow.outer.api.dto.R;

/**
 * @className: BaseApi
 * @author: xiaoge
 * @date: 2025/9/29 15:59
 * @Version: 1.0
 * @description:
 */
public interface BaseApi {

    /**
     * 检查条件是否满足
     *
     * @param checkConditionMatchDto
     * @return
     */

    R<Boolean> checkConditionMatch(CheckConditionMatchDto checkConditionMatchDto, String tenantId);
}

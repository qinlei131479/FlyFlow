package cc.flyflow.common.service.core;

import cc.flyflow.common.dto.CheckConditionMatchDto;
import cc.flyflow.common.dto.R;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/5/7 22:54
 */
public interface IBaseService {


    /**
     * 检查条件是否满足
     *
     * @param checkConditionMatchDto
     * @return
     */

    R<Boolean> checkConditionMatch(CheckConditionMatchDto checkConditionMatchDto,String tenantId);
}

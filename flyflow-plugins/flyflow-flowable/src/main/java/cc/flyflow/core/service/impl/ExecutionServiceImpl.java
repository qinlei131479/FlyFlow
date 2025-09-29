package cc.flyflow.core.service.impl;

import cc.flyflow.core.utils.ExecutionUtil;
import cc.flyflow.inner.api.api.core.ExecutionApi;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.utils.TenantUtil;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/1/20 17:00
 */
@Component
public class ExecutionServiceImpl implements ExecutionApi {
    /**
     * 查询下级执行id集合
     *
     * @param processInstanceId
     * @param executionId
     * @return
     */
    @Override
    public R<List<String>> queryChildrenExecutionIdList(String processInstanceId, String executionId) {
        List<String> childExecutionIdList = ExecutionUtil.getChildExecutionIdList(executionId, processInstanceId,
                TenantUtil.get());
        return R.success(childExecutionIdList);
    }
}

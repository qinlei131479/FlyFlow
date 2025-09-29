package cc.flyflow.inner.api.api.core;

import cc.flyflow.outer.api.dto.R;

import java.util.List;

/**
 * 执行处理
 */
public interface ExecutionApi {
    /**
     * 查询下级执行id集合
     *
     * @param processInstanceId
     * @param executionId
     * @return
     */
    R<List<String>> queryChildrenExecutionIdList(String processInstanceId, String executionId);

}

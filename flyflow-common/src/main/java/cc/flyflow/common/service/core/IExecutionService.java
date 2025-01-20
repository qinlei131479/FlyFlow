package cc.flyflow.common.service.core;

import cc.flyflow.common.dto.R;

import java.util.List;

/**
 * 执行处理
 */
public interface IExecutionService {
    /**
     * 查询下级执行id集合
     * @param processInstanceId
     * @param executionId
     * @return
     */
    R<List<String>> queryChildrenExecutionIdList(String processInstanceId, String executionId);

}

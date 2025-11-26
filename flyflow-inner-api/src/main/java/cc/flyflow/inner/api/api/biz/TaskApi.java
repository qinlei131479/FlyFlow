package cc.flyflow.inner.api.api.biz;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TaskParamDto;

/**
 * @className: TaskApi
 * @author: xiaoge
 * @date: 2025/9/25 22:00
 * @Version: 1.0
 * @description:
 */
public interface TaskApi {
    /**
     * 完成任务
     *
     * @param taskParamDto
     * @return
     */
    R<Object> completeSignContractTask(TaskParamDto taskParamDto);

}

package cc.flyflow.common.service.core;

import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.node.ProcessInstanceActivityQueryResultDto;

import java.util.List;

/**
 * 节点处理
 */
public interface IActivityService {

    /**
     * 根据流程实例id查询节点信息
     * @param processInstanceId
     * @return
     */
    R<List<ProcessInstanceActivityQueryResultDto>> queryListByProcessInstanceId(String processInstanceId);

}

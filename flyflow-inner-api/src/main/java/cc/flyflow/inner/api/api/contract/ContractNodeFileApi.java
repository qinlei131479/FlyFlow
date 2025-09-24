package cc.flyflow.inner.api.api.contract;

import cc.flyflow.inner.api.dto.request.contract.SaveNodeFileRecordAfterNodeStartedEvent;
import cc.flyflow.inner.api.dto.ProcessInstanceSignContractNodeFileRecordDto;

/**
 * @className: NodeFileApi
 * @author: zhj
 * @date: 2025/9/24 10:41
 * @Version: 1.0
 * @description:
 */
public interface ContractNodeFileApi {
    /**
     * 签署合同节点开始了 存储第一个合同文件
     * @param recordAfterNodeStartedEvent
     */
    void saveFileAfterNodeStarted(SaveNodeFileRecordAfterNodeStartedEvent recordAfterNodeStartedEvent);

    /**
     * 获取最新的
     *
     * @param nodeUniqueId
     * @param processInstanceId
     * @return
     */
    ProcessInstanceSignContractNodeFileRecordDto queryLatestByNodeUniqueId(String nodeUniqueId, String processInstanceId);



}

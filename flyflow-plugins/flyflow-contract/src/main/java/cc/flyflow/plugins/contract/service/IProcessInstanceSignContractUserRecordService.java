package cc.flyflow.plugins.contract.service;

import cc.flyflow.plugins.contract.entity.ProcessInstanceSignContractUserRecord;
import cc.flyflow.inner.api.dto.request.contract.SignContractTaskParam;
import cc.flyflow.outer.api.dto.R;
import com.mybatisflex.core.service.IService;

/**
 * @className: IProcessInstanceSignContractUserRecordService
 * @author: xiaoge
 * @date: 2025/9/9 14:30
 * @Version: 1.0
 * @description:
 */
public interface IProcessInstanceSignContractUserRecordService extends IService<ProcessInstanceSignContractUserRecord> {
    /**
     * 记录签署合同任务数据 并返回签署类型
     *
     * @param signContractTaskParam
     * @return
     */
    R<String> saveSignContractTaskDataAndReturnSealType(SignContractTaskParam signContractTaskParam);

}

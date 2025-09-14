package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ProcessInstanceSignContractUserRecord;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.sign_contract.SignContractTaskParam;
import com.mybatisflex.core.service.IService;

/**
 * @className: IProcessInstanceSignContractUserRecordService
 * @author: zhj
 * @date: 2025/9/9 14:30
 * @Version: 1.0
 * @description:
 */
public interface IProcessInstanceSignContractUserRecordService extends IService<ProcessInstanceSignContractUserRecord> {
    /**
     * 记录签署合同任务数据 并返回签署类型
     * @param signContractTaskParam
     * @return
     */
    R<Integer> saveSignContractTaskDataAndReturnSealType(SignContractTaskParam signContractTaskParam);

}

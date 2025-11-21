package cc.flyflow.inner.api.api.contract;

import cc.flyflow.inner.api.dto.ProcessInstanceSignContractUserRecordDto;
import cc.flyflow.inner.api.dto.request.contract.SignContractTaskParam;
import cc.flyflow.outer.api.dto.R;

import java.util.List;

/**
 * @className: ContractNodeUserApi
 * @author: xiaoge
 * @date: 2025/9/24 15:37
 * @Version: 1.0
 * @description:
 */
public interface ContractNodeUserApi {

    /**
     * 记录签署合同任务数据 并返回签署类型
     *
     * @param signContractTaskParam
     * @return
     */
    R<String> saveSignContractTaskDataAndReturnSealType(SignContractTaskParam signContractTaskParam);


    /**
     * 保存用户签署记录
     *
     * @param processInstanceSignContractUserRecordDtoList
     * @return
     */
    R<Object> saveSignContractUserRecordList(List<ProcessInstanceSignContractUserRecordDto> processInstanceSignContractUserRecordDtoList);


}

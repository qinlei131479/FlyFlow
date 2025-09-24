package cc.flyflow.inner.api.api.contract;

import cc.flyflow.common.dto.R;
import cc.flyflow.inner.api.dto.ProcessInstanceSignContractUserRecordDto;
import cc.flyflow.inner.api.dto.request.contract.SignContractTaskParam;

import java.util.List;

/**
 * @className: ContractNodeUserApi
 * @author: zhj
 * @date: 2025/9/24 15:37
 * @Version: 1.0
 * @description:
 */
public interface ContractNodeUserApi {

    /**
     * 记录签署合同任务数据 并返回签署类型
     * @param signContractTaskParam
     * @return
     */
    R<String> saveSignContractTaskDataAndReturnSealType(SignContractTaskParam signContractTaskParam);

    /**
     * 查询一条记录
     * @param userId
     * @param taskId
     * @param processInstanceId
     * @param signResult
     * @return
     */
    ProcessInstanceSignContractUserRecordDto queryOne(String userId,String taskId,String processInstanceId,Integer signResult);

    /**
     * 修改签署地址和结果
     * @param id
     * @param signUrl
     * @param signResult
     */
    void updateSignUrlAndSignResult(String id,String signUrl,int signResult);
    /**
     * 保存用户签署记录
     * @param processInstanceSignContractUserRecordDtoList
     * @return
     */
    R<Object> saveSignContractUserRecordList(List<ProcessInstanceSignContractUserRecordDto> processInstanceSignContractUserRecordDtoList);


}

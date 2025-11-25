package cc.flyflow.plugins.contract.service;

import cc.flyflow.plugins.contract.dto.request.SignContractDto;
import cc.flyflow.plugins.contract.dto.response.QuerySignContractInfo;
import cc.flyflow.outer.api.dto.R;

/**
 * 签署合同接口
 *
 * @className: ISignContractService
 * @author: xiaoge
 * @date: 2025/9/13 11:35
 * @Version: 1.0
 * @description:
 */
public interface ISignContractService {
    /**
     * 查询签署合同的信息
     *
     * @param taskId 任务id
     * @return
     */
    R<QuerySignContractInfo> querySignContractInfo(String taskId);

    /**
     *
     * @param signContractDto
     * @return
     */
    R<Object> sign(SignContractDto signContractDto);

}

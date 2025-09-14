package cc.flyflow.biz.service;

import cc.flyflow.biz.vo.contract.request.SignContractDto;
import cc.flyflow.biz.vo.contract.response.QuerySignContractInfo;
import cc.flyflow.common.dto.R;

/**
 * 签署合同接口
 * @className: ISignContractService
 * @author: zhj
 * @date: 2025/9/13 11:35
 * @Version: 1.0
 * @description:
 */
public interface ISignContractService {
    /**
     * 查询签署合同的信息
     * @param taskId 任务id
     * @return
     */
    R<QuerySignContractInfo> querySignContractInfo(String taskId);

    /**
     *
     * @param signContractDto
     * @return
     */
    R sign(SignContractDto signContractDto);

}

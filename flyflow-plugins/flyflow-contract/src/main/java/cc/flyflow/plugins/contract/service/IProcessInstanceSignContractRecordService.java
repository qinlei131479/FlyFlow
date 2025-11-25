package cc.flyflow.plugins.contract.service;

import cc.flyflow.plugins.contract.entity.ProcessInstanceSignContractRecord;
import cc.flyflow.inner.api.dto.request.core.SignContractFinishedParam;
import cc.flyflow.outer.api.dto.PageQueryDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.PageResultDto;
import com.mybatisflex.core.service.IService;

/**
 * @className: IProcessInstanceSignContractRecordService
 * @author: xiaoge
 * @date: 2025/9/23 20:29
 * @Version: 1.0
 * @description:
 */
public interface IProcessInstanceSignContractRecordService extends IService<ProcessInstanceSignContractRecord> {

    /**
     * 签署合同完成
     *
     * @param param
     * @return
     */
    R<Object> signContractFinishedEvent(SignContractFinishedParam param);

    /**
     * 查询列表
     *
     * @param pageQueryDto
     * @return
     */
    R<PageResultDto<ProcessInstanceSignContractRecord>> queryList(PageQueryDto pageQueryDto);

}

package cc.flyflow.biz.service;

import cc.flyflow.biz.entity.ProcessInstanceSignContractRecord;
import cc.flyflow.common.dto.PageQueryDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.PageResultDto;
import cc.flyflow.inner.api.dto.request.core.SignContractFinishedParam;
import com.mybatisflex.core.service.IService;

/**
 * @className: IProcessInstanceSignContractRecordService
 * @author: zhj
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
     * @param pageQueryDto
     * @return
     */
    R<PageResultDto<ProcessInstanceSignContractRecord>> queryList(PageQueryDto pageQueryDto);

}

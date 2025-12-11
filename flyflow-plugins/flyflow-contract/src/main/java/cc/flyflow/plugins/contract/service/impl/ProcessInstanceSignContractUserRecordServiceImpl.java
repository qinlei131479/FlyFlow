package cc.flyflow.plugins.contract.service.impl;

import cc.flyflow.plugins.contract.entity.ProcessInstanceSignContractUserRecord;
import cc.flyflow.plugins.contract.mapper.ProcessInstanceSignContractUserRecordMapper;
import cc.flyflow.plugins.contract.service.IProcessInstanceSignContractUserRecordService;
import cc.flyflow.inner.api.dto.request.contract.SignContractTaskParam;
import cc.flyflow.outer.api.constants.SignResultEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.exception.BusinessException;
import com.baomidou.lock.annotation.Lock4j;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @className: ProcessInstanceSignContractUserRecordServiceImpl
 * @author: xiaoge
 * @date: 2025/9/9 14:30
 * @Version: 1.0
 * @description:
 */
@Service
@Slf4j
public class ProcessInstanceSignContractUserRecordServiceImpl extends ServiceImpl<ProcessInstanceSignContractUserRecordMapper, ProcessInstanceSignContractUserRecord> implements IProcessInstanceSignContractUserRecordService {
    /**
     * 记录签署合同任务数据 并返回签署类型
     *
     * @param signContractTaskParam
     * @return
     */
    @Lock4j(name = "saveSignContractTaskDataAndReturnSealType", keys = "#p0.mainNodeUniqueId", expire = 30000, acquireTimeout = 60000)
    @Override
    public R<String> saveSignContractTaskDataAndReturnSealType(SignContractTaskParam signContractTaskParam) {
        ProcessInstanceSignContractUserRecord one = this.queryChain()
                .eq(ProcessInstanceSignContractUserRecord::getProcessInstanceId, signContractTaskParam.getProcessInstanceId())
                .eq(ProcessInstanceSignContractUserRecord::getNodeUniqueId, signContractTaskParam.getNodeUniqueId())
                .eq(ProcessInstanceSignContractUserRecord::getUserId, signContractTaskParam.getUserId())
                //未签署的
                .eq(ProcessInstanceSignContractUserRecord::getSignResult, SignResultEnum.UNSTARTED.getValue())
                .one();
        if (one == null) {
            throw new BusinessException("未查询到人员签署记录");
        }
        one.setTaskId(signContractTaskParam.getTaskId());
        //置为签署中
        one.setSignResult(SignResultEnum.PROCESSING.getValue());
        this.updateById(one);
        return R.success(one.getSealType());
    }
}

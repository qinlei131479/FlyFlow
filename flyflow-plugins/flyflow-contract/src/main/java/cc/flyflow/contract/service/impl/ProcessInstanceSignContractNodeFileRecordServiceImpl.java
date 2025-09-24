package cc.flyflow.contract.service.impl;

import cc.flyflow.contract.entity.ProcessInstanceSignContractNodeFileRecord;
import cc.flyflow.contract.mapper.ProcessInstanceSignContractNodeFileRecordMapper;
import cc.flyflow.contract.service.IProcessInstanceSignContractNodeFileRecordService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @className: ProcessInstanceSignContractNodeFileRecordServiceImpl
 * @author: zhj
 * @date: 2025/9/11 9:32
 * @Version: 1.0
 * @description:
 */
@Service
@Slf4j
public class ProcessInstanceSignContractNodeFileRecordServiceImpl extends ServiceImpl<ProcessInstanceSignContractNodeFileRecordMapper, ProcessInstanceSignContractNodeFileRecord> implements IProcessInstanceSignContractNodeFileRecordService {
}

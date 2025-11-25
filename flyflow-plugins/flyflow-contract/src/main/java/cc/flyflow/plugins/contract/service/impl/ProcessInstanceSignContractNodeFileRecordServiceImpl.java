package cc.flyflow.plugins.contract.service.impl;

import cc.flyflow.plugins.contract.entity.ProcessInstanceSignContractNodeFileRecord;
import cc.flyflow.plugins.contract.mapper.ProcessInstanceSignContractNodeFileRecordMapper;
import cc.flyflow.plugins.contract.service.IProcessInstanceSignContractNodeFileRecordService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @className: ProcessInstanceSignContractNodeFileRecordServiceImpl
 * @author: xiaoge
 * @date: 2025/9/11 9:32
 * @Version: 1.0
 * @description:
 */
@Service
@Slf4j
public class ProcessInstanceSignContractNodeFileRecordServiceImpl extends ServiceImpl<ProcessInstanceSignContractNodeFileRecordMapper, ProcessInstanceSignContractNodeFileRecord> implements IProcessInstanceSignContractNodeFileRecordService {
}

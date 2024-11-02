package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessInstanceSequenceRecord;
import cc.flyflow.biz.mapper.ProcessInstanceSequenceRecordMapper;
import cc.flyflow.biz.service.IProcessInstanceSequenceRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/2 23:36
 */
@Service
public class ProcessInstanceSequenceRecordServiceImpl extends ServiceImpl<ProcessInstanceSequenceRecordMapper,
        ProcessInstanceSequenceRecord> implements IProcessInstanceSequenceRecordService {
}

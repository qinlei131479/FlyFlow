package cc.flyflow.biz.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cc.flyflow.biz.entity.ProcessInstanceFormValueChangeRecord;
import cc.flyflow.biz.mapper.ProcessInstanceFormValueChangeRecordMapper;
import cc.flyflow.biz.service.IProcessInstanceFormValueChangeRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/2/22 22:31
 */
@Service
@Slf4j
public class ProcessInstanceFormValueChangeRecordServiceImpl extends ServiceImpl<ProcessInstanceFormValueChangeRecordMapper,ProcessInstanceFormValueChangeRecord> implements IProcessInstanceFormValueChangeRecordService {
}

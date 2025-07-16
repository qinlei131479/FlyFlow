package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessInstanceAssignUserExceptionRecord;
import cc.flyflow.biz.mapper.ProcessInstanceAssignUserExceptionMapper;
import cc.flyflow.biz.service.IProcessInstanceAssignUserExceptionService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * @className: ProcessInstanceAssignUserExceptionServiceImpl
 * @author: zhj
 * @date: 2025/7/16 18:30
 * @Version: 1.0
 * @description:
 */
@Service
@Component
public class ProcessInstanceAssignUserExceptionServiceImpl extends ServiceImpl<ProcessInstanceAssignUserExceptionMapper, ProcessInstanceAssignUserExceptionRecord> implements IProcessInstanceAssignUserExceptionService {
}

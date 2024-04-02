package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessInstanceExecution;
import cc.flyflow.biz.mapper.ProcessInstanceExecutionMapper;
import cc.flyflow.biz.service.IProcessInstanceExecutionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/2 14:45
 */
@Service
@Slf4j
public class ProcessInstanceExecutionServiceImpl extends ServiceImpl<ProcessInstanceExecutionMapper,
        ProcessInstanceExecution> implements IProcessInstanceExecutionService {
}

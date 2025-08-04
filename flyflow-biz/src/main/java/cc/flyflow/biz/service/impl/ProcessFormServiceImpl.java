package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessForm;
import cc.flyflow.biz.mapper.ProcessFormMapper;
import cc.flyflow.biz.service.IProcessFormService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ProcessFormServiceImpl extends ServiceImpl<ProcessFormMapper,ProcessForm> implements IProcessFormService
         {



}

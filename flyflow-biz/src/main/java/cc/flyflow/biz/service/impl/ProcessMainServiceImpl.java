package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessMain;
import cc.flyflow.biz.mapper.ProcessMainMapper;
import cc.flyflow.biz.service.IProcessMainService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ProcessMainServiceImpl extends ServiceImpl<ProcessMainMapper, ProcessMain> implements IProcessMainService  {

}

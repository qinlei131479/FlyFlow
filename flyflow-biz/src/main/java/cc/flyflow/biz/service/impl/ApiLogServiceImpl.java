package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ApiLog;
import cc.flyflow.biz.mapper.ApiLogMapper;
import cc.flyflow.biz.service.IApiLogService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ApiLogServiceImpl extends ServiceImpl<ApiLogMapper,ApiLog> implements IApiLogService {

}

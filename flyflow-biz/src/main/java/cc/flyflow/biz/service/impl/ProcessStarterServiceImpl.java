package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessStarter;
import cc.flyflow.biz.mapper.ProcessStarterMapper;
import cc.flyflow.biz.service.IProcessStarterService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 流程发起人 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-30
 */
@Service
public class ProcessStarterServiceImpl extends ServiceImpl<ProcessStarterMapper, ProcessStarter> implements IProcessStarterService {


}

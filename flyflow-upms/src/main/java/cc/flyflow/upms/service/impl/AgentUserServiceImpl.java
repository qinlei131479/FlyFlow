package cc.flyflow.upms.service.impl;

import cc.flyflow.upms.entity.AgentUser;
import cc.flyflow.upms.mapper.AgentUserMapper;
import cc.flyflow.upms.service.ILocalAgentUserService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @className: AgentUserServiceImpl
 * @author: xiaoge
 * @date: 2025/7/18 17:41
 * @Version: 1.0
 * @description:
 */
@Service
@Slf4j
public class AgentUserServiceImpl extends ServiceImpl<AgentUserMapper, AgentUser> implements ILocalAgentUserService {
}

package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.AgentUser;
import cc.flyflow.biz.local.service.ILocalAgentUserService;
import cc.flyflow.biz.mapper.AgentUserMapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @className: AgentUserServiceImpl
 * @author: zhj
 * @date: 2025/7/18 17:41
 * @Version: 1.0
 * @description:
 */
@Service
@Slf4j
public class AgentUserServiceImpl extends ServiceImpl<AgentUserMapper,AgentUser> implements ILocalAgentUserService {
}

package cc.flyflow.upms.service.impl;


import cc.flyflow.upms.entity.UserRole;
import cc.flyflow.upms.mapper.UserRoleMapper;
import cc.flyflow.upms.service.ILocalUserRoleService;
import cc.flyflow.upms.service.ITenantClearService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户-角色 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class LocalUserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements ILocalUserRoleService,
        ITenantClearService<UserRole> {


}

package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.UserRole;
import cc.flyflow.biz.local.mapper.UserRoleMapper;
import cc.flyflow.biz.local.service.ILocalUserRoleService;
import cc.flyflow.biz.service.ITenantClearService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
public class LocalUserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements ILocalUserRoleService, ITenantClearService {


    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
}

package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Role;
import cc.flyflow.biz.entity.UserRole;
import cc.flyflow.biz.local.mapper.RoleMapper;
import cc.flyflow.biz.local.service.ILocalRoleService;
import cc.flyflow.biz.local.service.ILocalUserRoleService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.biz.vo.role.CreateRoleParamVo;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.RoleDto;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 角色 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class LocalRoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements ILocalRoleService, ITenantClearService {
    @Resource
    private ILocalUserRoleService userRoleService;

    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }





    /**
     * 创建角色
     *
     * @param roleDto
     * @return
     */
    @Transactional
    @Override
    public R create(CreateRoleParamVo roleDto) {
        String tenantId = roleDto.getTenantId();
        String key = roleDto.getId();
        Long count =
                this.lambdaQuery().eq(Role::getKey, key).eq(StrUtil.isNotBlank(tenantId),Role::getTenantId,tenantId).count();
        if (count > 0) {
            return R.fail("角色编码已存在");
        }
        String name = roleDto.getName();
        count = this.lambdaQuery().eq(Role::getName, name).eq(StrUtil.isNotBlank(tenantId),Role::getTenantId,tenantId).count();
        if (count > 0) {
            return R.fail("角色名字已存在");
        }
        Role role = new Role();
        role.setName(name);
        role.setKey(key);
        role.setStatus(roleDto.getStatus());
        role.setTenantId(tenantId);
//        role.setUserId((UserUtil.getCurrentUserId()));
        this.save(role);
        return R.success();
    }

    /**
     * 修改角色
     *
     * @param roleDto
     * @return
     */
    @Override
    public R edit(RoleDto roleDto) {
        String tenantId = TenantUtil.get();
        String key = roleDto.getId();
        Long count = this.lambdaQuery()
                .eq(Role::getKey, key)
                .count();
        if (count == 0) {
            return R.fail("角色不存在");
        }
        String name = roleDto.getName();
        count = this.lambdaQuery().ne(Role::getKey, key)
                .eq(Role::getName, name)
                .count();
        if (count > 0) {
            return R.fail("角色名字已存在");
        }

        this.lambdaUpdate()
                .set(Role::getName, roleDto.getName())
                .set(Role::getStatus, roleDto.getStatus())
//                .set(Role::getUserId, UserUtil.getCurrentUserId())
                .eq(Role::getKey, key)
                .update(new Role());

        return R.success();
    }

    /**
     * 删除角色
     *
     * @param roleDto
     * @return
     */
    @Transactional
    @Override
    public R delete(RoleDto roleDto) {
        this.lambdaUpdate().eq(Role::getKey, roleDto.getId()).remove();
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getRoleId, roleDto.getId());
        userRoleService.remove(queryWrapper);
        return R.success();
    }

}

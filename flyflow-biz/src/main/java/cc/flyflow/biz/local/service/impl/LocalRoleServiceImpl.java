package cc.flyflow.biz.local.service.impl;

import cc.flyflow.biz.entity.Role;
import cc.flyflow.biz.entity.UserRole;
import cc.flyflow.biz.local.mapper.RoleMapper;
import cc.flyflow.biz.local.service.ILocalRoleService;
import cc.flyflow.biz.local.service.ILocalUserRoleService;
import cc.flyflow.biz.service.ITenantClearService;
import cc.flyflow.biz.vo.role.CreateRoleParamVo;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.RoleDto;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;

/**
 * <p>
 * 角色 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
@Service
public class LocalRoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements ILocalRoleService,
        ITenantClearService<Role> {
    @Resource
    private ILocalUserRoleService userRoleService;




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
                this.count(QueryWrapper.create().eq(Role::getKey, key).eq(Role::getTenantId,tenantId,StrUtil.isNotBlank(tenantId)));
        if (count > 0) {
            return R.fail("角色编码已存在");
        }
        String name = roleDto.getName();
        count = this.count(QueryWrapper.create().eq(Role::getName, name).eq(Role::getTenantId,tenantId,StrUtil.isNotBlank(tenantId)));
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
        Long count = this
                .count(QueryWrapper.create() .eq(Role::getKey, key));
        if (count == 0) {
            return R.fail("角色不存在");
        }
        String name = roleDto.getName();
        count = this.count(QueryWrapper.create().ne(Role::getKey, key)
                .eq(Role::getName, name));
        if (count > 0) {
            return R.fail("角色名字已存在");
        }

        this.updateChain()
                .set(Role::getName, roleDto.getName())
                .set(Role::getStatus, roleDto.getStatus())
//                .set(Role::getUserId, UserUtil.getCurrentUserId())
                .eq(Role::getKey, key)
                .update();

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
        if(StrUtil.equals(roleDto.getId(), FlyFlowConstant.Organization.ROOT_ROLE)){
            return R.fail("不允许删除超级管理员角色");
        }
        this.remove(QueryWrapper.create().eq(Role::getKey, roleDto.getId()));
        userRoleService.remove(QueryWrapper.create().eq(UserRole::getRoleId, roleDto.getId()));
        return R.success();
    }

}

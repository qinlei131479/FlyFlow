package cc.flyflow.upms.service.impl;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.role.CreateRoleParam;
import cc.flyflow.upms.dto.request.role.DelRoleParam;
import cc.flyflow.upms.dto.request.role.EditRoleParam;
import cc.flyflow.upms.entity.Role;
import cc.flyflow.upms.entity.UserRole;
import cc.flyflow.upms.mapper.RoleMapper;
import cc.flyflow.upms.service.ILocalRoleService;
import cc.flyflow.upms.service.ILocalUserRoleService;
import cc.flyflow.upms.service.ITenantClearService;
import cn.hutool.core.text.CharSequenceUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public R<Object> create(CreateRoleParam roleDto) {
        String tenantId = roleDto.getTenantId();
        String key = roleDto.getKey();
        Long count =
                this.count(QueryWrapper.create().eq(Role::getKey, key).eq(Role::getTenantId, tenantId, CharSequenceUtil.isNotBlank(tenantId)));
        if (count > 0) {
            return R.fail("角色编码已存在");
        }
        String name = roleDto.getName();
        count = this.count(QueryWrapper.create().eq(Role::getName, name).eq(Role::getTenantId, tenantId, CharSequenceUtil.isNotBlank(tenantId)));
        if (count > 0) {
            return R.fail("角色名字已存在");
        }
        Role role = new Role();
        role.setName(name);
        role.setKey(key);
        role.setStatus(roleDto.getStatus());
        role.setTenantId(tenantId);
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
    public R<Object> edit(EditRoleParam roleDto) {
        String key = roleDto.getKey();
        Long count = this
                .count(QueryWrapper.create().eq(Role::getKey, key));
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
    public R<Object> delete(DelRoleParam roleDto) {
        if (CharSequenceUtil.equals(roleDto.getKey(), FlyFlowConstant.Organization.ROOT_ROLE)) {
            return R.fail("不允许删除超级管理员角色");
        }
        this.remove(QueryWrapper.create().eq(Role::getKey, roleDto.getKey()));
        userRoleService.remove(QueryWrapper.create().eq(UserRole::getRoleId, roleDto.getKey()));
        return R.success();
    }

}

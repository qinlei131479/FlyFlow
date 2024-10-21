package cc.flyflow.biz.local.service;

import cc.flyflow.biz.entity.Role;
import cc.flyflow.biz.vo.role.CreateRoleParamVo;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.RoleDto;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 角色 服务类
 * </p>
 *
 * @author Vincent
 * @since 2023-06-08
 */
public interface ILocalRoleService extends IService<Role> {


    /**
     * 创建角色
     *
     * @param roleDto
     * @return
     */
    R create(CreateRoleParamVo roleDto);

    /**
     * 修改角色
     *
     * @param roleDto
     * @return
     */
    R edit(RoleDto roleDto);

    /**
     * 删除角色
     *
     * @param roleDto
     * @return
     */
    R delete(RoleDto roleDto);

}

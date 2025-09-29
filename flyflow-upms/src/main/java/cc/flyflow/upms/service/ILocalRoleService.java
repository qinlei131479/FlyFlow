package cc.flyflow.upms.service;

import cc.flyflow.outer.api.dto.R;
import cc.flyflow.upms.dto.request.role.CreateRoleParam;
import cc.flyflow.upms.dto.request.role.DelRoleParam;
import cc.flyflow.upms.dto.request.role.EditRoleParam;
import cc.flyflow.upms.entity.Role;
import com.mybatisflex.core.service.IService;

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
    R<Object> create(CreateRoleParam roleDto);

    /**
     * 修改角色
     *
     * @param roleDto
     * @return
     */
    R<Object> edit(EditRoleParam roleDto);

    /**
     * 删除角色
     *
     * @param roleDto
     * @return
     */
    R<Object> delete(DelRoleParam roleDto);

}

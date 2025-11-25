package cc.flyflow.outer.api.sync.api.biz;

import cc.flyflow.outer.api.dto.R;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/16 8:29
 */
public interface RoleSyncEventApi {

    /**
     * 创建角色
     *
     * @param roleId
     * @param roleName
     * @return
     */
    R<Object> createRole(String roleId, String roleName);

    R<Object> createRole(String roleId, String roleName, String userId);

    /**
     * 修改角色
     *
     * @param roleId
     * @param roleName
     * @return
     */
    R<Object> modifyRole(String roleId, String roleName);

    /**
     * 删除角色
     *
     * @param roleId
     * @return
     */
    R<Object> deleteRole(String roleId);

    R<Object> deleteRole(String roleId, String userId);

}

package cc.flyflow.common.sync.api.biz;

import cc.flyflow.common.dto.R;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/16 8:29
 */
public interface RoleSyncEventApi {

    /**
     * 创建角色
     * @param roleId
     * @param roleName
     * @return
     */
    R createRole(String roleId, String roleName);
    R createRole(String roleId, String roleName,String userId);

    /**
     * 修改角色
     * @param roleId
     * @param roleName
     * @return
     */
    R modifyRole(String roleId, String roleName);

    /**
     * 删除角色
     *
     * @param roleId
     * @return
     */
    R deleteRole(String roleId);
    R deleteRole(String roleId,String userId);

}

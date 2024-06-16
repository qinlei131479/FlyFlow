package cc.flyflow.common.sync.api.third;

import cc.flyflow.common.dto.third.RoleDto;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/16 20:56
 */
public interface RoleApi {

    /**
     * 查询所有的角色
     * @return
     */
    List<RoleDto> queryAllRole();

    /**
     * 根据角色查询用户id列表
     * @param roleId
     * @return
     */
    List<String> queryUserIdListByRoleId(String roleId);

}

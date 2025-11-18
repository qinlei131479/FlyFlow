package cc.flyflow.outer.api.sync.api.biz;

import cc.flyflow.outer.api.dto.R;

import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/16 8:29
 */
public interface UserSyncEventApi {

    /**
     * 新增用户
     *
     * @param userId
     * @return
     */
    R<Object> createUser(String userId);

    /**
     * 用户删除
     *
     * @param userId
     * @return
     */
    R<Object> deleteUser(String userId);

    /**
     * 修改用户
     *
     * @param userId
     * @return
     */
    R<Object> modifyUser(String userId);

    /**
     * 修改了用户部门
     *
     * @param userId
     * @param deptIdList
     * @return
     */
    R<Object> changeUserDept(String userId, List<String> deptIdList);

    /**
     * 修改用户角色
     *
     * @param userId
     * @param roleIdList
     * @return
     */
    R<Object> changeUserRole(String userId, List<String> roleIdList);


}

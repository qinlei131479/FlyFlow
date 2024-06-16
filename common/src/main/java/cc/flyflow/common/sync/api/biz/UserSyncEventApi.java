package cc.flyflow.common.sync.api.biz;

import cc.flyflow.common.dto.R;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/16 8:29
 */
public interface UserSyncEventApi {

    /**
     * 新增用户
     * @param userId
     * @return
     */
    R createUser(String userId);

    /**
     * 用户删除
     * @param userId
     * @return
     */
    R deleteUser(String userId);

    /**
     * 修改用户
     * @param userId
     * @return
     */
    R modifyUser(String userId);

    /**
     * 修改了用户部门
     * @param userId
     * @param deptIdList
     * @return
     */
    R changeUserDept(String userId, List<String> deptIdList);

    /**
     * 修改用户角色
     * @param userId
     * @param roleIdList
     * @return
     */
    R changeUserRole(String userId, List<String> roleIdList);



}

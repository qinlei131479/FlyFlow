package cc.flyflow.common.sync.api.third;

import cc.flyflow.common.dto.third.UserDetailDto;
import cc.flyflow.common.dto.third.UserDto;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/16 20:56
 */
public interface UserApi {


    /**
     * 根据部门查询用户列表
     * @param deptId
     * @return
     */
    List<UserDto> queryUserListByDept(String deptId);

    /**
     * 获取用户详情
     * @param userId
     * @return
     */
    UserDetailDto queryDetail(String userId);

}

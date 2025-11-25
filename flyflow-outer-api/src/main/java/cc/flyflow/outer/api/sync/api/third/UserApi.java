package cc.flyflow.outer.api.sync.api.third;

import cc.flyflow.outer.api.dto.third.PageResultSyncDto;
import cc.flyflow.outer.api.dto.third.UserDetailDto;
import cc.flyflow.outer.api.dto.third.UserDto;

import java.util.List;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/16 20:56
 */
public interface UserApi {


    /**
     * 根据部门查询用户列表
     * 钉钉sass用了这种方式
     *
     * @param deptId
     * @return
     */
    List<UserDto> queryUserListByDept(String deptId);

    /**
     * 根据游标查询用户id和部门列表
     * 企微用了
     *
     * @param cursor
     * @return key是用户id value是部门id
     */
    PageResultSyncDto<UserDto> queryUserList(String cursor);

    /**
     * 获取用户详情
     *
     * @param userId
     * @return
     */
    UserDetailDto queryDetail(String userId);

    /**
     * 根据手机号获取用户id
     *
     * @param phone
     * @return
     */
    String getUserIdByPhone(String phone);
}

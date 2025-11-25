package cc.flyflow.inner.api.api.upms;


import cc.flyflow.inner.api.dto.response.LoginUserDto;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.dto.third.UserPropertyDto;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 查询用户信息的api
 *
 * @className: UserApi
 * @author: xiaoge
 * @date: 2025/9/22 9:44
 * @Version: 1.0
 * @description:
 */
public interface UserApi {
    /**
     * 根据手机号和状态获取用户信息
     *
     * @param phone  手机号
     * @param status {@link StatusEnum}
     * @return 用户对象
     */
    LoginUserDto queryUserByPhoneAndStatus(String phone, Integer status);

    /**
     * 根据用户id和加密的密码判断用户是否存证
     *
     * @param userId
     * @param password
     * @return
     */
    boolean checkUserExistByIdAndPassword(String userId, String password);

    /**
     * 修改用户的手机号
     *
     * @param userId
     * @param phone
     */
    void updateUserPhone(String userId, String phone);

    /**
     * 获取用户信息
     *
     * @param userId
     * @return
     */
    UserDto getUser(String userId, String tenantId);

    /**
     * 获取用户角色id列表
     *
     * @param userId
     * @return
     */
    List<String> loadRoleIdListByUserId(String userId);

    /**
     * 根据用户属性查询列表
     * @param userQueryDto
     * @return
     */
    /**
     * 根据部门id集合和角色id集合 获取用户列表
     *
     * @param deptIdList  部门id集合
     * @param roleKeyList 角色key集合
     * @param postIdList
     * @param labelIdList
     * @return
     */
    List<UserPropertyDto> queryUserListByDeptIdListAndRoleIdList(List<String> deptIdList, List<String> roleKeyList,
                                                                 List<String> postIdList,
                                                                 List<List<String>> labelIdList
    );

    /**
     * 根据用户id获取权限id列表
     *
     * @param userId
     * @return
     */
    List<String> loadPermissionIdListByUserId(String userId);

    /**
     * 获取所有权限id列表
     *
     * @return
     */
    List<String> loadAllPermissionIdList();

    /**
     * 根据用户id查询岗位id
     *
     * @param userId
     * @return
     */
    List<String> loadPostIdListByUserId(String userId);

    /**
     * 根据用户id查询所任部门主管的部门id集合
     * @param userId
     * @return
     */
    List<String> loadDeptIdOfLeaderListByUserId(String userId);

    /**
     * 获取用户的标签id集合
     *
     * @param userId 用户id
     * @return 第一个值是标签组id  第二个是标签id
     */
    List<List<String>> loadLabelIdListByUserId(String userId);

    /**
     * 查询子级的用户id
     *
     * @param userId 用户id
     * @return
     */
    List<String> getChildUserIdList(String userId);

    /**
     * 批量获取用户
     *
     * @param userIdList
     * @param tenantId
     * @return
     */
    Map<String, UserDto> batchGetUser(Set<String> userIdList, String tenantId);

    /**
     * 根据名字或者部门id搜索用户
     *
     * @param name
     * @param deptId
     * @return
     */
    List<UserDto> searchUser(String name, String deptId);


}

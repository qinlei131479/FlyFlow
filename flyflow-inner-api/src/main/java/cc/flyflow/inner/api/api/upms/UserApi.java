package cc.flyflow.inner.api.api.upms;


import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.inner.api.dto.response.LoginUserDto;

/**
 * 查询用户信息的api
 * @className: UserApi
 * @author: zhj
 * @date: 2025/9/22 9:44
 * @Version: 1.0
 * @description:
 */
public interface UserApi {
    /**
     * 根据手机号和状态获取用户信息
     * @param phone 手机号
     * @param status {@link cc.flyflow.common.constants.StatusEnum}
     * @return 用户对象
     */
    LoginUserDto queryUserByPhoneAndStatus(String phone, Integer status);

    /**
     * 根据用户id和加密的密码判断用户是否存证
     * @param userId
     * @param password
     * @return
     */
    boolean checkUserExistByIdAndPassword(String userId,String password);

    /**
     * 修改用户的手机号
     * @param userId
     * @param phone
     */
    void updateUserPhone(String userId,String phone);

    /**
     * 获取用户信息
     * @param userId
     * @return
     */
    UserDto getUser(String userId, String tenantId);
}

package cc.flyflow.biz.innerapi;

import cc.flyflow.biz.convert.UserConvert;
import cc.flyflow.biz.entity.User;
import cc.flyflow.biz.local.service.ILocalDeptUserService;
import cc.flyflow.biz.local.service.ILocalUserService;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.inner.api.api.upms.UserApi;
import cc.flyflow.inner.api.dto.response.LoginUserDto;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @className: UserApiImpl
 * @author: zhj
 * @date: 2025/9/22 15:50
 * @Version: 1.0
 * @description:
 */
@Component
public class UserApiImpl implements UserApi {

    @Resource
    private ILocalUserService localUserService;

    /**
     * 根据手机号和状态获取用户信息
     *
     * @param phone  用户id
     * @param status {@link StatusEnum}
     * @return 用户对象
     */
    @Override
    public LoginUserDto queryUserByPhoneAndStatus(String phone, Integer status) {

        User u = localUserService.getOne(QueryWrapper.create().eq(User::getPhone, phone)

                .eq(User::getStatus, StatusEnum.ENABLE.getValue()));
        if (u != null) {
            LoginUserDto loginUserDto = new LoginUserDto();
            loginUserDto.setId(u.getId());
            loginUserDto.setPasswordKey(u.getPasswordKey());

            return loginUserDto;
        }

        return null;
    }

    /**
     * 根据用户id和加密的密码判断用户是否存证
     *
     * @param userId
     * @param password
     * @return
     */
    @Override
    public boolean checkUserExistByIdAndPassword(String userId, String password) {
        return  localUserService.exists(QueryWrapper.create()
                .eq(User::getPassword, password)
                .eq(User::getId,userId));
    }

    /**
     * 修改用户的手机号
     *
     * @param userId
     * @param phone
     */
    @Override
    public void updateUserPhone(String userId, String phone) {
            localUserService.updateChain()
                    .set(User::getPhone, phone)
                    .eq(User::getId,userId)
                    .update();
    }

    /**
     * 获取用户信息
     *
     * @param userId
     * @param tenantId
     * @return
     */
    @Override
    public UserDto getUser(String userId, String tenantId) {
        ILocalDeptUserService deptUserService = SpringUtil.getBean(ILocalDeptUserService.class);
        ILocalUserService localUserService = SpringUtil.getBean(ILocalUserService.class);
        UserConvert userConvert = SpringUtil.getBean(UserConvert.class);

        String currentTenantId = StrUtil.blankToDefault(tenantId, TenantUtil.get());

        return TenantManager.withoutTenantCondition(() -> {

            User user = localUserService.getOne(QueryWrapper.create().eq(User::getId, userId).eq(User::getTenantId,
                    currentTenantId));


            if (user == null) {
                return null;
            }
            UserDto userDto = userConvert.toDto(user);
            userDto.setDeptIdList(deptUserService.queryDeptIdList(userId, currentTenantId));
            return userDto;
        });
    }
}

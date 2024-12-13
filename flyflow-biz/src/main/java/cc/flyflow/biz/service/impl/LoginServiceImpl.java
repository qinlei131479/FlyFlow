package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.entity.User;
import cc.flyflow.biz.local.service.ILocalUserService;
import cc.flyflow.biz.service.ILoginService;
import cc.flyflow.biz.service.IRoleMenuService;
import cc.flyflow.biz.utils.ApiLogUtil;
import cc.flyflow.biz.utils.DdHttpUtil;
import cc.flyflow.biz.utils.PasswordUtil;
import cc.flyflow.biz.vo.RolePermissionConfigVO;
import cc.flyflow.biz.vo.UserBizVO;
import cc.flyflow.biz.vo.auth.LoginToken;
import cc.flyflow.biz.vo.auth.LoginTokenV1;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.LoginPlatEnum;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.dto.third.auth.AutoLoginDto;
import cc.flyflow.common.utils.PlatformUtil;
import cc.flyflow.common.utils.ThreadLocalUtil;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.useragent.UserAgent;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@Slf4j
public class LoginServiceImpl implements ILoginService {


    @Value("${login.captcha}")
    private Boolean captcha;

    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private ILocalUserService localUserService;
    @Resource
    private RolePermissionConfigVO rolePermissionConfigVO;


    @Resource
    private IRoleMenuService roleMenuService;

    /**
     * 登录
     *
     * @param userBizVO
     * @return
     */
    @Override
    public R login(UserBizVO userBizVO) {

        return loginAtWeb(userBizVO, LoginPlatEnum.ADMIN);
    }

    /**
     * h5登录
     *
     * @param userBizVO
     * @return
     */
    @Override
    public R loginAtH5(UserBizVO userBizVO) {

        return loginAtWeb(userBizVO, LoginPlatEnum.H5);
    }

    /**
     * 网页登录
     *
     * @param userBizVO
     * @param platform
     * @return
     */
    private R loginAtWeb(UserBizVO userBizVO, LoginPlatEnum platform) {

        if (captcha) {
            //是否开启了验证码
            Object cacheVerifyCode =
                    redisTemplate.opsForValue().get(FlyFlowConstant.RedisKeyClass.VERIFY_CODE_CACHE_PREFIX + userBizVO.getVerifyCodeKey());
            if (cacheVerifyCode == null) {
                return R.fail("验证码已过期，请重新输入");
            } else {
                // 验证码比对
                if (!StrUtil.equalsIgnoreCase(userBizVO.getVerifyCode(), Convert.toStr(cacheVerifyCode))) {
                    return R.fail("验证码错误");

                }
            }
        }

        String phone = userBizVO.getPhone();


        User u = localUserService.getOne(QueryWrapper.create().eq(User::getPhone, phone)

                .eq(User::getStatus, StatusEnum.ENABLE.getValue()));
        if (u == null) {
            return R.fail("账号或者密码错误");
        }
        //对接登录

        String password = userBizVO.getPassword();
        log.info("最终密码：{}",PasswordUtil.produceFinalPassword(password,u.getPasswordKey()));

        {
            long count = localUserService.count(QueryWrapper.create()
                    .eq(User::getPassword, PasswordUtil.produceFinalPassword(password,u.getPasswordKey()))
                    .eq(User::getId,u.getId()));

            if (count<1) {
                return R.fail("账号或者密码错误");
            }
        }


        if (u == null) {
            return R.fail("账号或者密码错误");
        }

        //记录API日志
        ApiLogUtil.write(null, null, null, u.getId(), null, null, "用户登录", "账号密码登录成功", true);

        StpUtil.login(u.getId(), platform.getValue());

        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();


        return R.success(getLoginTokenInfo(tokenInfo));
    }

    private LoginToken getLoginTokenInfo(SaTokenInfo saTokenInfo) {

        Set<String> roleKeySet = null;
        if (rolePermissionConfigVO.getAllPermission()) {
            roleKeySet = CollUtil.newHashSet(FlyFlowConstant.Organization.ROOT_ROLE);
        } else {
            List<String> strings =
                    ApiStrategyFactory.getStrategy().loadRoleIdListByUserId(Convert.toStr(saTokenInfo.getLoginId()));
            roleKeySet = CollUtil.newHashSet(strings);
        }
        LoginTokenV1 loginToken = BeanUtil.toBean(saTokenInfo, LoginTokenV1.class);


        loginToken.setRoles(roleKeySet);
        if (CollUtil.isNotEmpty(roleKeySet)) {
            Set<String> data = roleMenuService.listRolePerms(roleKeySet).getData();
            List<String> disablePermission = rolePermissionConfigVO.getDisablePermission();
            if (CollUtil.isNotEmpty(disablePermission)) {
                disablePermission.forEach(data::remove);
            }
            loginToken.setPermissions(data);

        } else {
            loginToken.setPermissions(new HashSet<>());
        }

        Object loginId = saTokenInfo.getLoginId();


        //获取用户信息
        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(Convert.toStr(loginId), null);
        loginToken.setAvatarUrl(userDto.getAvatarUrl());
        loginToken.setAvatar(userDto.getAvatarUrl());

        loginToken.setName(userDto.getName());
        loginToken.setNickname(userDto.getName());

        loginToken.setPhone(userDto.getPhone());
        loginToken.setUsername(userDto.getPhone());
        loginToken.setUserId(userDto.getId());
        loginToken.setAccessToken(saTokenInfo.getTokenValue());

        loginToken.setTenantId(userDto.getTenantId());
        return loginToken;
    }


    /**
     * token登录
     *
     * @param token
     * @return
     */
    @Override
    public R loginByToken(String token) {
        String userId = ApiStrategyFactory.getStrategy().getUserIdByToken(token);
        if (StrUtil.isBlank(userId)) {
            return R.fail("获取用户失败，请重试");
        }

        String userAgentStr = ThreadLocalUtil.getUserAgentStr();
        UserAgent userAgent = ThreadLocalUtil.getUserAgent();
        if (PlatformUtil.isDingTalk(userAgentStr)) {
            StpUtil.login(userId, LoginPlatEnum.DING_TALK.getValue());
        } else if (PlatformUtil.isFeiShu(userAgentStr)) {
            StpUtil.login(userId, LoginPlatEnum.FEI_SHU.getValue());
        } else if (PlatformUtil.isWxWork(userAgentStr)) {
            StpUtil.login(userId, LoginPlatEnum.WX_WORK.getValue());
        } else if (userAgent.isMobile()) {
            StpUtil.login(userId, LoginPlatEnum.H5.getValue());
        } else {
            StpUtil.login(userId, LoginPlatEnum.ADMIN.getValue());
        }

        //记录API日志
        ApiLogUtil.write(null, null, null, userId, null, null, "用户登录", "通过Token登录成功", true);


        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        return R.success(getLoginTokenInfo(tokenInfo));
    }

    /**
     * 退出登录
     *
     * @return
     */
    @Override
    public R logout() {
        boolean login = StpUtil.isLogin();
        if (login) {
            StpUtil.logout(StpUtil.getLoginId());
        }

        return R.success();
    }

    /**
     * 钉钉登录
     *
     * @param authCode
     * @return
     */
    @Override
    public R loginAtDingTalk(String authCode) {

        //钉钉企业内部应用
        String userId = DdHttpUtil.getUserIdByCodeAtMiniApp(authCode).getData();


        StpUtil.login(userId, LoginPlatEnum.DING_TALK.getValue());

        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        //记录API日志
        ApiLogUtil.write(null, null, null, userId, null, null, "用户登录", "钉钉授权码登录成功", true);

        return R.success(getLoginTokenInfo(tokenInfo));
    }

    /**
     * 获取登录地址
     *
     * @return
     */
    @Override
    public R getLoginUrl() {
        return R.success(ApiStrategyFactory.getStrategy().getLoginUrl());
    }

    /**
     * 获取登录参数
     *
     * @return
     */
    @Override
    public R getLoginParam(Map<String, Object> paramMap) {
        return R.success(ApiStrategyFactory.getStrategy().getLoginParam(paramMap));

    }

    /**
     * 自动登录
     *
     * @param autoLoginDto
     * @return
     */
    @Override
    public R autoLogin(AutoLoginDto autoLoginDto) {
        SaLoginModel loginModel = new SaLoginModel();
        loginModel.setToken(autoLoginDto.getToken());
        loginModel.setDevice(autoLoginDto.getDevice());
//        StpUtil.login(autoLoginDto.getLoginId(), loginModel);
        return R.success();
    }
}

package cc.flyflow.auth.service.impl;

import cc.flyflow.auth.dto.request.LoginDto;
import cc.flyflow.auth.dto.response.LoginUrlDto;
import cc.flyflow.auth.service.ILoginService;
import cc.flyflow.auth.strategy.LoginStrategyFactory;
import cc.flyflow.inner.api.api.upms.TenantApi;
import cc.flyflow.inner.api.api.upms.UserApi;
import cc.flyflow.inner.api.dto.response.LoginTenantDto;
import cc.flyflow.inner.api.dto.response.LoginToken;
import cc.flyflow.inner.api.dto.response.LoginUserDto;
import cc.flyflow.inner.api.utils.PasswordUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.LoginPlatEnum;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.TenantDto;
import cc.flyflow.outer.api.sync.api.third.LoginApi;
import cc.flyflow.outer.api.utils.PlatformUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.outer.api.utils.ThreadLocalUtil;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.useragent.UserAgent;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class LoginServiceImpl implements ILoginService {


    @Value("${login.captcha:true}")
    private Boolean captcha;

    @Resource
    private StringRedisTemplate stringRedisTemplate;


    @Resource
    private UserApi userApi;

    @Resource
    private TenantApi tenantApi;

    /**
     * 登录
     *
     * @param userBizVO
     * @return
     */
    @Override
    public R login(LoginDto userBizVO) {

        return loginAtWeb(userBizVO, LoginPlatEnum.ADMIN);
    }

    /**
     * h5登录
     *
     * @param userBizVO
     * @return
     */
    @Override
    public R<LoginToken> loginAtH5(LoginDto userBizVO) {

        return loginAtWeb(userBizVO, LoginPlatEnum.H5);
    }

    /**
     * 网页登录
     *
     * @param userBizVO
     * @param platform
     * @return
     */
    private R<LoginToken> loginAtWeb(LoginDto userBizVO, LoginPlatEnum platform) {

        if (captcha.booleanValue()) {
            //是否开启了验证码
            String cacheVerifyCode =
                    stringRedisTemplate.opsForValue().get(FlyFlowConstant.RedisKeyClass.VERIFY_CODE_CACHE_PREFIX + userBizVO.getVerifyCodeKey());
            if (cacheVerifyCode == null) {
                return R.fail("验证码已过期，请重新输入");
            } else {
                // 验证码比对
                if (!CharSequenceUtil.equalsIgnoreCase(userBizVO.getVerifyCode(), cacheVerifyCode)) {
                    return R.fail("验证码错误");

                }
            }
        }

        String phone = userBizVO.getPhone();


        LoginUserDto u = userApi.queryUserByPhoneAndStatus(phone, StatusEnum.ENABLE.getValue());

        if (u == null) {
            return R.fail("账号或者密码错误");
        }
        //对接登录

        String password = userBizVO.getPassword();
        log.info("最终密码：{}", PasswordUtil.produceFinalPassword(password, u.getPasswordKey()));


        boolean b = userApi.checkUserExistByIdAndPassword(u.getId(), PasswordUtil.produceFinalPassword(password, u.getPasswordKey()));
        if (!b) {
            return R.fail("账号或者密码错误");
        }


        StpUtil.login(u.getId(), platform.getValue());

        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();


        return (getLoginTokenInfo(tokenInfo));
    }

    private R<LoginToken> getLoginTokenInfo(SaTokenInfo saTokenInfo) {
        LoginToken loginToken = new LoginToken();
        loginToken.setTokenValue(saTokenInfo.getTokenValue());
        loginToken.setTokenName(saTokenInfo.getTokenName());
        loginToken.setTenantId(TenantUtil.get());
        return R.success(loginToken);
    }


    /**
     * token登录
     *
     * @param token
     * @return
     */
    @Override
    public R loginByToken(String token) {
        String userId = LoginStrategyFactory.getStrategy().getUserIdByToken(token);
        if (CharSequenceUtil.isBlank(userId)) {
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


        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        return (getLoginTokenInfo(tokenInfo));
    }

    /**
     * 退出登录
     *
     * @return
     */
    @Override
    public R<Object> logout() {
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
        LoginApi bean = SpringUtil.getBean(LoginApi.class);
        String userId = bean.getUserIdByScanCode(authCode);
        if (CharSequenceUtil.isBlank(userId)) {
            return R.fail("获取授权失败");
        }

        StpUtil.login(userId, LoginPlatEnum.DING_TALK.getValue());

        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        return (getLoginTokenInfo(tokenInfo));
    }

    /**
     * 获取登录地址
     *
     * @return
     */
    @Override
    public R<LoginUrlDto> getLoginUrl() {
        LoginUrlDto loginUrlDto = LoginStrategyFactory.getStrategy().getLoginUrl();
        return R.success(loginUrlDto);
    }

    /**
     * 获取登录参数
     *
     * @return
     */
    @Override
    public R<Object> getLoginParam(Map<String, Object> paramMap) {
        return R.success(LoginStrategyFactory.getStrategy().getLoginParam(paramMap));

    }

    /**
     * 根据手机号查询租户列表
     *
     * @param phone
     * @return
     */
    @Override
    public R<List<LoginTenantDto>> queryTenantListByPhone(String phone) {
        List<TenantDto> list = tenantApi.queryByPhone(phone);

        List<LoginTenantDto> loginTenantDtos = new ArrayList<>();

        for (TenantDto tenant : list) {
            LoginTenantDto tenantDto = new LoginTenantDto();
            tenantDto.setTenantId(tenant.getTenantId());
            tenantDto.setName(tenant.getName());
            loginTenantDtos.add(tenantDto);
        }
        return R.success(loginTenantDtos);
    }
}

package cc.flyflow.auth.strategy;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.extra.spring.SpringUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录策略
 *
 * @className: LoginStrategy
 * @author: xiaoge
 * @date: 2025/9/22 14:41
 * @Version: 1.0
 * @description:
 */
public interface LoginStrategy {
    /**
     * 获取登录地址
     *
     * @return
     */
    default cc.flyflow.auth.dto.response.LoginUrlDto getLoginUrl() {
        String property = SpringUtil.getProperty("login.captcha");
        String tenantEnable = SpringUtil.getProperty("tenant.enable");
        return cc.flyflow.auth.dto.response.LoginUrlDto.builder().innerUrl(true)
                .url("/aplogin")
                .captcha(Convert.toBool(property))
                .tenantEnable(Convert.toBool(tenantEnable))
                .build();

    }

    /**
     * 获取登录参数
     * 钉钉扫码登录使用
     * 其他业务视情况决定是否启用
     *
     * @return
     */
    default Object getLoginParam(Map<String, Object> paramMap) {
        return new HashMap<>();
    }

    /**
     * 根据token获取用户id
     * 处理自动登录接口请求的
     * 若账号密码登录，不需要对接该接口
     *
     * @param token
     * @return
     */
    default String getUserIdByToken(String token) {
        Object loginIdByToken = StpUtil.getLoginIdByToken(token);
        return loginIdByToken == null ? null : loginIdByToken.toString();
    }

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(String key) {
        LoginStrategyFactory.register(key, this);
    }


}

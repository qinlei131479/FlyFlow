package cc.flyflow.auth.strategy.impl.login;

import cc.flyflow.auth.strategy.LoginStrategy;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.auth.dto.response.LoginUrlDto;
import cc.flyflow.outer.api.sync.api.third.LoginApi;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.FS, matchIfMissing = false)
public class FsAuthApi implements LoginStrategy, InitializingBean {


    /**
     * 获取登录地址
     *
     * @return
     */
    @Override
    public LoginUrlDto getLoginUrl() {
        return LoginUrlDto.builder().innerUrl(true).url("/fslogin").captcha(false).build();


    }

    /**
     * 获取登录参数
     *
     * @return
     */
    @Override
    public Object getLoginParam(Map<String, Object> paramMap) {
        LoginApi bean = SpringUtil.getBean(LoginApi.class);

        return bean.getLoginParam(paramMap);
    }


    /**
     * 根据token获取用户id
     * 处理登录接口请求的
     *
     * @param token
     * @return
     */
    @Override
    public String getUserIdByToken(String token) {

        LoginApi bean = SpringUtil.getBean(LoginApi.class);
        return bean.getUserIdByCode(token);


    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AppPlatformClass.FS);
    }
}

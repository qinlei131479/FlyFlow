package cc.flyflow.auth.strategy.impl.login;

import cc.flyflow.auth.strategy.LoginStrategy;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.LOCAL, matchIfMissing = false)
public class LocalAuthApi implements LoginStrategy, InitializingBean {







    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AppPlatformClass.LOCAL);
    }
}

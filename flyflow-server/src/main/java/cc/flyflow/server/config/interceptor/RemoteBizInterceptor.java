package cc.flyflow.server.config.interceptor;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.utils.ThreadLocalAuthUtil;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.outer.api.utils.ThreadLocalUtil;
import cn.hutool.core.lang.Assert;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.UserAuthType.HEADER_USER_ID_KEY;


/**
 * 业务层接口交易
 * @author xiaoge
 * @description
 * @date 2025-11-28 10:20
 */
@Configuration
@Slf4j
@Order(400)
public class RemoteBizInterceptor extends BaseInterceptor {


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

                String clientIp = ThreadLocalUtil.getClientIp();
                //租户id
                String tenantId = TenantUtil.get();

                //TODO 可以在此处添加ip校验等其他安全行措施


                String currentUserId = request.getHeader(HEADER_USER_ID_KEY);
                Assert.notBlank(currentUserId,"请传递登录人ID");

                if(true){
                    throw new BusinessException("请在此处添加安全校验");
                }


                UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);
                if (userDto == null || userDto.getStatus() != StatusEnum.ENABLE.getValue().intValue()) {
                    log.info("已登录 未查询到用户 地址:{} 租户id:{} 用户id:{}", request.getServletPath(), tenantId, currentUserId);
                    //退出登录

                    loginError(response, "通过登录的用户id未查询到数据库相对应的用户");
                    return false;
                }
                ThreadLocalAuthUtil.putUserId(currentUserId);

                return true;
            }


        }).addPathPatterns("/remote-biz/**");


    }



}

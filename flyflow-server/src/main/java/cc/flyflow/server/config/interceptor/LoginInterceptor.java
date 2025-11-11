package cc.flyflow.server.config.interceptor;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.inner.api.utils.ThreadLocalAuthUtil;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.ResultCode;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.log.StaticLog;
import com.yomahub.tlog.context.TLogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.PrintWriter;


/**
 * @author Huijun Zhao
 * @description
 * @date 2023-08-04 10:20
 */
@Configuration
@Slf4j
@Order(400)
public class LoginInterceptor implements WebMvcConfigurer {


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {


                        //已登录loginid


                        //不是自定义
                        //  先判断satoken的
                        boolean login = StpUtil.isLogin();
                        //未登录 还是web的
                        if (!login) {
                            log.debug("未登录地址:{}", request.getServletPath());
                            loginError(response, "校验未登录");
                            return false;
                        }


                        ThreadLocalAuthUtil.putUserId(StpUtil.getLoginIdAsString());


                        String currentUserId = UserUtil.getCurrentUserId();

                        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);
                        if (userDto == null || userDto.getStatus() != StatusEnum.ENABLE.getValue().intValue()) {
                            log.info("已登录 未查询到用户 地址:{} 租户id:{} 用户id:{}", request.getServletPath(), TenantUtil.get(), currentUserId);
                            //退出登录
                            StpUtil.logout();
                            loginError(response, "通过登录的用户id未查询到数据库相对应的用户");
                            return false;
                        }
                        return true;
                    }


                }).addPathPatterns("/**")
                .excludePathPatterns(
                        "/login/*",
                        "/qw/*",
                        "/remote/*",
                        "/test/*",
                        "/web/*",
                        "/css/*",
                        "/img/*",
                        "/fonts/*",
                        "/core/*",
                        "/core/*/*",
                        "/js/*",
                        "*.ico",
                        "/error",
                        "/process-instance/notifyReceiveTask",
                        "/file/show/*/*",
                        "/file/show/*",
                        "/koTime",
                        "/koTime/*",
                        "/doc.html",
                        "/webjars/*",
                        "/webjars/*/*",
                        "/favicon.ico",
                        "/v3/api-docs/*",
                        "/v3/api-docs",
                        "/swagger-resources"
                )
        ;


    }


    @SneakyThrows
    private void loginError(HttpServletResponse response, String msg) {

        StaticLog.info("登录失败，错误原因：{}", msg);
        response.setContentType("text/html; charset=UTF-8");
        R<Object> fail = R.fail(CharSequenceUtil.isNotBlank(msg) ? msg : ResultCode.TOKEN_EXPIRED.getLabel());
        fail.setCode(ResultCode.TOKEN_EXPIRED.getValue());
        fail.setTraceId(TLogContext.getTraceId());
        PrintWriter writer = response.getWriter();
        writer.append(JsonUtil.toJSONString(fail));

    }


}

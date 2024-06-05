package cc.flyflow.web.config.interceptor;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.exception.ResultCode;
import cc.flyflow.common.utils.JsonUtil;
import cn.dev33.satoken.stp.StpUtil;
import com.yomahub.tlog.context.TLogContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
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

                        boolean login = StpUtil.isLogin();
                        if(!login){
                            log.debug("未登录地址:{}", request.getServletPath());
                            R fail = R.fail(ResultCode.TOKEN_EXPIRED.getMsg());
                            fail.setCode(ResultCode.TOKEN_EXPIRED.getCode());
                            fail.setTraceId(TLogContext.getTraceId());
                            PrintWriter writer = response.getWriter();
                            writer.append(JsonUtil.toJSONString(fail));
                            return false;
                        }
                        String currentUserId = UserUtil.getCurrentUserId();

                        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);
                        if (userDto == null || userDto.getStatus() != StatusEnum.ENABLE.getValue()) {
                            log.info("已登录 未查询到用户 地址:{}", request.getServletPath());
                            //退出登录
                            StpUtil.logout();
                            R fail = R.fail(ResultCode.TOKEN_EXPIRED.getMsg());
                            fail.setCode(ResultCode.TOKEN_EXPIRED.getCode());
                            fail.setTraceId(TLogContext.getTraceId());
                            PrintWriter writer = response.getWriter();
                            writer.append(JsonUtil.toJSONString(fail));
                            return false;
                        }
                        return true;
                    }
                }).addPathPatterns("/**")
                .excludePathPatterns(
                        "/login/*",
                        "/api/login/*",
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
                        "/api/process-instance/notifyMsgEvent",
                        "/process-instance/notifyMsgEvent",
                        "/api/file/show/*",
                        "/api/file/show/*/*",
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


}

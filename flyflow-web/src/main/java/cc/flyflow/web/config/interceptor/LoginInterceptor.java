package cc.flyflow.web.config.interceptor;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.exception.ResultCode;
import cc.flyflow.common.utils.JsonUtil;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.yomahub.tlog.context.TLogContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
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
                        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
                        String tokenValue = tokenInfo.getTokenValue();
                        String currentUserId = ApiStrategyFactory.getStrategy().getUserIdByToken(tokenValue);
                        if(StrUtil.isBlank(currentUserId)){
                            loginError(response, "token无效");
                            return false;
                        }

                        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);
                        if (userDto == null || userDto.getStatus() != StatusEnum.ENABLE.getValue().intValue()) {
                            log.info("已登录 未查询到用户 地址:{}", request.getServletPath());
                            //退出登录
                            loginError(response, "通过登录的用户id未查询到数据库相对应的用户");
                            return false;
                        }
                        //每次登录下 自动过期 为了鉴权用
                        SaLoginModel loginModel = new SaLoginModel();
                        loginModel.setToken(tokenValue);
                        loginModel.setTimeout(5);
                        StpUtil.login(currentUserId, loginModel);
                        ThreadLocalBizUtil.putUserId(currentUserId);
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
                        "/process-instance/notifyMsgEvent",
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

    private static void loginError(HttpServletResponse response, String msg) throws IOException {
        log.info("登录失败，错误原因：{}",msg);
        response.setContentType("text/html; charset=UTF-8");
        R fail = R.fail(StrUtil.isNotBlank(msg) ? msg : ResultCode.TOKEN_EXPIRED.getLabel());
        fail.setCode(ResultCode.TOKEN_EXPIRED.getValue());
        fail.setTraceId(TLogContext.getTraceId());
        PrintWriter writer = response.getWriter();
        writer.append(JsonUtil.toJSONString(fail));
    }


}

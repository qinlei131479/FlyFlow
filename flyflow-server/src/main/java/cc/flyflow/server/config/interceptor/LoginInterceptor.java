package cc.flyflow.server.config.interceptor;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.biz.vo.AuthConfiguration;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.ResultCode;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.inner.api.utils.ThreadLocalAuthUtil;
import cc.flyflow.inner.api.utils.UserUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;
import com.yomahub.tlog.context.TLogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;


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



                        AuthConfiguration authConfiguration = SpringUtil.getBean(AuthConfiguration.class);

                        //已登录loginid
                        boolean loginOk = false;
                        if (!StrUtil.equals(authConfiguration.getType(), FlyFlowConstant.UserAuthType.CUSTOM)) {
                            //不是自定义
                            //  先判断satoken的
                            boolean login = StpUtil.isLogin();
                            //未登录 还是web的
                            if (!login && StrUtil.equals(authConfiguration.getType(), FlyFlowConstant.UserAuthType.WEB)) {
                                StaticLog.debug("未登录地址:{}", request.getServletPath());
                                loginError(response, "校验未登录");
                                return false;
                            }
                            if (login) {
                                loginOk = true;
                                ThreadLocalAuthUtil.putUserId(StpUtil.getLoginIdAsString());

                            }
                        }
                        if (!loginOk) {
                            //未登录
                            if (!StrUtil.equals(authConfiguration.getType(), FlyFlowConstant.UserAuthType.WEB)) {
                                String authCode = request.getHeader(FlyFlowConstant.UserAuthType.HEADER_USER_ID_KEY);
                                if (StrUtil.isBlank(authCode)) {
                                    loginError(response, "从请求头未获取到token信息");
                                    return false;
                                } else {
                                    //校验jwt


                                    List<String> ipList = authConfiguration.getIpList();
                                    if (CollUtil.isEmpty(ipList)) {
                                        loginError(response, "未配置ip白名单");
                                        return false;
                                    }

                                    String clientIP = JakartaServletUtil.getClientIP(request);
                                    if (!ipList.contains(clientIP)) {
                                        loginError(response, StrUtil.format("ip:[{}]不在允许范围内", clientIP));
                                        return false;
                                    }

                                    ThreadLocalAuthUtil.putUserId(authCode);
                                }
                            } else {
                                boolean login = StpUtil.isLogin();
                                if (!login) {
                                    StaticLog.debug("未登录地址:{}", request.getServletPath());
                                    loginError(response, "校验未登录");
                                    return false;
                                }
                            }
                        }
                        String currentUserId = UserUtil.getCurrentUserId();

                        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);
                        if (userDto == null || userDto.getStatus() != StatusEnum.ENABLE.getValue().intValue()) {
                            StaticLog.info("已登录 未查询到用户 地址:{} 租户id:{} 用户id:{}", request.getServletPath(), TenantUtil.get(), currentUserId);
                            //退出登录
                            StpUtil.logout();
                            loginError(response, "通过登录的用户id未查询到数据库相对应的用户");
                            return false;
                        }
                        return true;
                    }

                    @Override
                    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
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

    private void loginError(HttpServletResponse response, String msg) {
        try {
            StaticLog.info("登录失败，错误原因：{}", msg);
            response.setContentType("text/html; charset=UTF-8");
            R fail = R.fail(StrUtil.isNotBlank(msg) ? msg : ResultCode.TOKEN_EXPIRED.getLabel());
            fail.setCode(ResultCode.TOKEN_EXPIRED.getValue());
            fail.setTraceId(TLogContext.getTraceId());
            PrintWriter writer = response.getWriter();
            writer.append(JsonUtil.toJSONString(fail));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


}

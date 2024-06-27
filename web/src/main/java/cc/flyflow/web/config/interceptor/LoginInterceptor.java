package cc.flyflow.web.config.interceptor;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.utils.ThreadLocalBizUtil;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.biz.vo.AuthConfiguration;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.exception.ResultCode;
import cc.flyflow.common.utils.JsonUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.ServletUtil;
import cn.hutool.extra.spring.SpringUtil;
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
                                log.debug("未登录地址:{}", request.getServletPath());
                                loginError(response, null);
                                return false;
                            }
                            if (login) {
                                loginOk = true;
                                ThreadLocalBizUtil.putUserId(StpUtil.getLoginIdAsString());

                            }
                        }
                        if (!loginOk) {
                            //未登录
                            if (!StrUtil.equals(authConfiguration.getType(), FlyFlowConstant.UserAuthType.WEB)) {
                                String authCode = request.getHeader(FlyFlowConstant.UserAuthType.HEADER_USER_ID_KEY);
                                if (StrUtil.isBlank(authCode)) {
                                    loginError(response, null);
                                    return false;
                                } else {
                                    //校验jwt


                                    List<String> ipList = authConfiguration.getIpList();
                                    if (CollUtil.isEmpty(ipList)) {
                                        loginError(response, "未配置ip白名单");
                                        return false;
                                    }

                                    String clientIP = ServletUtil.getClientIP(request);
                                    if (!ipList.contains(clientIP)) {
                                        loginError(response, StrUtil.format("ip:[{}]不在允许范围内", clientIP));
                                        return false;
                                    }

                                    ThreadLocalBizUtil.putUserId(authCode);
                                }
                            } else {
                                boolean login = StpUtil.isLogin();
                                if (!login) {
                                    log.debug("未登录地址:{}", request.getServletPath());
                                    loginError(response, null);
                                    return false;
                                }
                            }
                        }
                        String currentUserId = UserUtil.getCurrentUserId();

                        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);
                        if (userDto == null || userDto.getStatus() != StatusEnum.ENABLE.getValue().intValue()) {
                            log.info("已登录 未查询到用户 地址:{}", request.getServletPath());
                            //退出登录
                            StpUtil.logout();
                            loginError(response, null);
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

    private static void loginError(HttpServletResponse response, String msg) throws IOException {
        R fail = R.fail(StrUtil.isNotBlank(msg) ? msg : ResultCode.TOKEN_EXPIRED.getLabel());
        fail.setCode(ResultCode.TOKEN_EXPIRED.getValue());
        fail.setTraceId(TLogContext.getTraceId());
        PrintWriter writer = response.getWriter();
        writer.append(JsonUtil.toJSONString(fail));
    }


}

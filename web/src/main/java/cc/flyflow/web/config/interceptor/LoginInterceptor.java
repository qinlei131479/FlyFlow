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
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.ServletUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.JWTValidator;
import cn.hutool.jwt.signers.JWTSignerUtil;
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
import java.util.Date;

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
                        if (StrUtil.equals(authConfiguration.getType(), FlyFlowConstant.UserAuthType.HEADER)) {
                            String jwtCode = request.getHeader(FlyFlowConstant.UserAuthType.HEADER_KEY);
                            if (StrUtil.isBlank(jwtCode)) {
                                loginError(response, null);
                                return false;
                            } else {
                                //校验jwt
                                JWTValidator.of(jwtCode).validateAlgorithm(JWTSignerUtil.hs256(authConfiguration.getKey().getBytes())).validateDate(new Date());
                                //获取jwt中的值
                                final JWT jwt = JWTUtil.parseToken(jwtCode);
                                Object userId = jwt.getPayload("userId");
                                if (StrUtil.isBlankIfStr(userId)) {
                                    loginError(response, null);
                                    return false;
                                }
                                if(CollUtil.isNotEmpty(authConfiguration.getIpList())){
                                    String clientIP = ServletUtil.getClientIP(request);
                                    if(!authConfiguration.getIpList().contains(clientIP)){
                                        loginError(response, StrUtil.format("ip:[{}]不在允许范围内",clientIP));
                                        return false;
                                    }
                                }
                                ThreadLocalBizUtil.putUserId(Convert.toStr(userId));
                            }
                        } else {
                            boolean login = StpUtil.isLogin();
                            if (!login) {
                                log.debug("未登录地址:{}", request.getServletPath());
                                loginError(response, null);
                                return false;
                            }
                        }
                        String currentUserId = UserUtil.getCurrentUserId();

                        UserDto userDto = ApiStrategyFactory.getStrategy().getUser(currentUserId, null);
                        if (userDto == null || userDto.getStatus() != StatusEnum.ENABLE.getValue()) {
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

    private static void loginError(HttpServletResponse response,String msg) throws IOException {
        R fail = R.fail(StrUtil.isNotBlank(msg)?msg:ResultCode.TOKEN_EXPIRED.getLabel());
        fail.setCode(ResultCode.TOKEN_EXPIRED.getValue());
        fail.setTraceId(TLogContext.getTraceId());
        PrintWriter writer = response.getWriter();
        writer.append(JsonUtil.toJSONString(fail));
    }


}

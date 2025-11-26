package cc.flyflow.server.config.interceptor;

import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.ThreadLocalUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


/**
 * 平台拦截器 区分手机还是pc
 * @author xiaoge
 */
@Configuration
@Slf4j
@Order(300)
public class PlatformInterceptor implements WebMvcConfigurer {

    /**
     * 请求耗时报警时间
     */
    public static final Logger logger = LoggerFactory.getLogger("RECORDLogger");


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {


                        String requestFrom = request.getHeader("flyflow-request-from");
                        String requestUi = request.getHeader("flyflow-request-ui");

                        logger.info("请求来源：{} 请求UI:{}", requestFrom,requestUi);


                        String userAgent = request.getHeader("User-Agent");

                        String userId = UserUtil.getCurrentUserId();

                        if (!CharSequenceUtil.equalsAny(request.getRequestURI(), "/message/unreadNum")) {
                            logger.info("请求地址：{} 请求参数：{} 当前用户id：{} userAgent：{} 请求ip：{}",
                                    request.getRequestURI(), JsonUtil.toJSONString(request.getParameterMap())
                                    , userId,
                                    userAgent, JakartaServletUtil.getClientIP(request)
                            );
                        }

                        UserAgent agent = UserAgentUtil.parse(userAgent);

                        ThreadLocalUtil.putUserAgent(agent);
                        ThreadLocalUtil.putUserAgentStr(userAgent);
                        ThreadLocalUtil.putIp(JakartaServletUtil.getClientIP(request));
                        ThreadLocalUtil.putRequestFrom(requestFrom);

                        return true;
                    }

                    @Override
                    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
                        ThreadLocalUtil.clear();
                        if (!CharSequenceUtil.equalsAny(request.getRequestURI(), "/message/unreadNum")) {
                            logger.info("请求结束");
                        }
                    }
                })
                .addPathPatterns("/**/**");
    }


}

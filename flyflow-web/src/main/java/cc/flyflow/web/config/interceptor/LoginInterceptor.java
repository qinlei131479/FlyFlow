package cc.flyflow.web.config.interceptor;

import cc.flyflow.biz.api.ApiStrategyFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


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
                        return ApiStrategyFactory.getStrategy().handleLoginInterceptor(request, response, handler);
                    }

                    @Override
                    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
                        ApiStrategyFactory.getStrategy().handleLoginInterceptorAfterCompletion(request, response, handler, ex);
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




}

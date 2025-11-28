package cc.flyflow.server.config.interceptor;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.ResultCode;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.third.TenantDto;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.text.CharSequenceUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

/**
 * 租户拦截器
 *
 * @author xiaoge
 */
@Configuration
@Slf4j
@Order(100)
public class TenantInterceptor extends BaseInterceptor {


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
                        String servletPath = request.getServletPath();

                        //获取请求头的租户id
                        String tenantId = request.getHeader(FlyFlowConstant.Organization.HTTP_HEADER_TENANT_ID_KEY);

                        if (CharSequenceUtil.isNotBlank(tenantId)) {
                            TenantUtil.put(tenantId);
                            //判断租户是否存在
                            TenantDto tenant = ApiStrategyFactory.getStrategy().getTenant(tenantId);
                            if (tenant == null || tenant.getStatus() != StatusEnum.ENABLE.getValue().intValue()) {
                                commonError(response, "租户不存在",ResultCode.TENANT_FORBIDDEN);
                                return false;
                            }
                        } else {
                            if (!CharSequenceUtil.containsAny(servletPath,
                                    "/file/show",
                                    "/login/getLoginUrl",
                                    "/login/captcha",
                                    "/qw/**",
                                    "/doc.html",
                                    "/koTime",
                                    "/koTime/*",
                                    "/swagger-resources"
                            )) {
                                log.debug("http请求头未找到租户id:{}", servletPath);
                            }
                        }

                        return true;
                    }


                    @Override
                    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {

                        TenantUtil.clear();

                    }
                }).addPathPatterns("/**")
                .excludePathPatterns(
                        "/login/logout",
                        "/qw/**",
                        "/remote/**",
                        "/login/captcha",
                        "**.js",
                        "**.css")
        ;


    }


}

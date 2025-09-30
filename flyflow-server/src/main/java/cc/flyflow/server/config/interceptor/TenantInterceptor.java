package cc.flyflow.server.config.interceptor;

import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.ResultCode;
import cc.flyflow.outer.api.constants.StatusEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.TenantDto;
import cc.flyflow.outer.api.utils.JsonUtil;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.yomahub.tlog.context.TLogContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.PrintWriter;

/**
 * 租户拦截器
 */
@Configuration
@Slf4j
@Order(100)
public class TenantInterceptor implements WebMvcConfigurer {


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
                        String servletPath = request.getServletPath();

                        //获取请求头的租户id
                        String tenantId = request.getHeader(FlyFlowConstant.VariableKey.HTTP_HEADER_TENANT_ID_KEY);
                        if (CharSequenceUtil.isNotBlank(tenantId) && !CharSequenceUtil.equals(tenantId,
                                TenantUtil.getDefaultTenantId())) {
                            TenantUtil.put(tenantId);
                            if (!CharSequenceUtil.containsAny(servletPath, "/remote")) {
                                //判断租户是否存在
                                TenantDto tenant = ApiStrategyFactory.getStrategy().getTenant(tenantId);

                                if (tenant == null || tenant.getStatus() != StatusEnum.ENABLE.getValue().intValue()) {
                                    response.setContentType("text/html; charset=UTF-8");
                                    R<Object> fail = R.fail(ResultCode.TENANT_FORBIDDEN.getLabel());
                                    fail.setCode(ResultCode.TENANT_FORBIDDEN.getValue());
                                    fail.setTraceId(TLogContext.getTraceId());
                                    PrintWriter writer = response.getWriter();
                                    writer.append(JsonUtil.toJSONString(fail));
                                    return false;
                                }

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

                        "/login/captcha", "**.js",
                        "**.css")
        ;


    }


}

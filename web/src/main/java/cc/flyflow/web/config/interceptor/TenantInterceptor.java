package cc.flyflow.web.config.interceptor;

import cc.flyflow.biz.entity.Tenant;
import cc.flyflow.biz.service.ITenantService;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.exception.ResultCode;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.util.StrUtil;
import com.yomahub.tlog.context.TLogContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

/**
 * 租户拦截器
 */
@Configuration
@Slf4j
@Order(100)
public class TenantInterceptor implements WebMvcConfigurer {

    @Resource
    private ITenantService tenantService;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

                        //获取请求头的租户id
                        String tenantId = request.getHeader(ProcessInstanceConstant.VariableKey.HTTP_HEADER_TENANT_ID_KEY);
                        if (StrUtil.isNotBlank(tenantId)) {
                            TenantUtil.put(tenantId);
                            //判断租户是否存在
                            Long count = tenantService.lambdaQuery()
                                    .eq(Tenant::getTenantId, tenantId)
                                    .eq(Tenant::getStatus, StatusEnum.ENABLE.getValue())
                                    .count();
                            if (count <= 0) {

                                R fail = R.fail(ResultCode.TENANT_FORBIDDEN.getMsg());
                                fail.setCode(ResultCode.TENANT_FORBIDDEN.getCode());
                                fail.setTraceId(TLogContext.getTraceId());
                                PrintWriter writer = response.getWriter();
                                writer.append(JsonUtil.toJSONString(fail));
                                return false;
                            }


                        } else {
                            String servletPath = request.getServletPath();
                            if (!StrUtil.containsAny(servletPath,
                                    "/file/show",
                                    "/login/getLoginUrl",
                                    "/login/captcha",
                                    "/doc.html",
                                    "/koTime",
                                    "/koTime/*",
                                    "/swagger-resources"
                            )) {
                                log.warn("http请求头未找到租户id:{}", servletPath);
                            }
                        }

                        return true;
                    }


                    @Override
                    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {

                        TenantUtil.clear();

                    }
                }).addPathPatterns("/**")
                .excludePathPatterns("/login/getLoginUrl",
                        "/login/queryTenantListByPhone",
                        "/login/logout",
                        "/login/captcha", "**.js",
                        "**.css")
        ;


    }


}

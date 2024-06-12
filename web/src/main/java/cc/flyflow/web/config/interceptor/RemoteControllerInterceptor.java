package cc.flyflow.web.config.interceptor;

import cc.flyflow.common.dto.R;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.web.config.dto.RemoteIpDto;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.ServletUtil;
import com.yomahub.tlog.context.TLogContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

/**
 * remotecontroller拦截器
 * 主要是该接口不需要登录 主要是内网使用的 所有添加该拦截器 拦截ip 或者自定义拦截做安全验证
 */
@Component
@Slf4j
@Order(700)
public class RemoteControllerInterceptor implements WebMvcConfigurer {

    @Resource
    private RemoteIpDto remoteIpDto;




    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
                        String clientIP = ServletUtil.getClientIP(request);
                        if(!remoteIpDto.getIpList().contains(clientIP)){
                            R fail = R.fail(StrUtil.format("当前ip[{}]不允许访问:{}",clientIP,request.getServletPath()));
                            fail.setTraceId(TLogContext.getTraceId());
                            PrintWriter writer = response.getWriter();
                            writer.append(JsonUtil.toJSONString(fail));
                            return false;
                        }

                        return true;
                    }


                    @Override
                    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {



                    }
                }).addPathPatterns("/remote/**");


    }


}

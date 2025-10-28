package cc.flyflow.server.config.interceptor;

import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.ResultCode;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.yomahub.tlog.context.TLogContext;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.PrintWriter;
import java.time.Duration;


/**
 * 操作频率拦截器 针对url必须满足上一个结束下一个才能 操作
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-08-04 10:20
 */
@Configuration
@Slf4j
@Order(410)
public class OperLimitInterceptor implements WebMvcConfigurer {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private static final String OPER_LIMIT_KEY = "flyflow:oper_limit_key_{}_{}";

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

                        String key = StrUtil.format(OPER_LIMIT_KEY, UserUtil.getCurrentUserId(), request.getServletPath());
                        Boolean b = stringRedisTemplate.opsForValue().setIfAbsent(key, IdUtil.fastSimpleUUID(), Duration.ofMinutes(1));
                        if(!b){
                            requestError(response, "请求太频繁，请稍后再试");
                            return false;
                        }
                        return b;

                    }

                    @Override
                    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
                        String key = StrUtil.format(OPER_LIMIT_KEY, UserUtil.getCurrentUserId());
                        stringRedisTemplate.delete(key);

                    }
                })
                .addPathPatterns(
                        "/task/abstainVoteTask",
                        "/task/completeTask",
                        "/task/refuseTask",
                        "/task/completeClaimTask",
                        "/task/completeVoteTask",
                        "/task/claimTask",
                        "/task/unclaimTask",
                        "/task/delegateTask",
                        "/task/resolveTask",
                        "/task/setAssignee",
                        "/task/addAssignee",
                        "/task/reject",
                        "/task/revoke",
                        "/task/setAssigneeByAdmin",
                        "/task/cancelProcessInstanceByAdmin",
                        "/task/delAssignee",
                        "/task/completeHandleTask"

                )
        ;


    }
    @SneakyThrows
    private void requestError(HttpServletResponse response, String msg) {

        response.setContentType("text/html; charset=UTF-8");
        R<Object> fail = R.fail(CharSequenceUtil.isNotBlank(msg) ? msg : ResultCode.REQUEST_LIMIT.getLabel());
        fail.setCode(ResultCode.REQUEST_LIMIT.getValue());
        fail.setTraceId(TLogContext.getTraceId());
        PrintWriter writer = response.getWriter();
        writer.append(JsonUtil.toJSONString(fail));

    }


}

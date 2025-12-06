package cc.flyflow.inner.api.utils;

import cc.flyflow.inner.api.config.log.NotWriteLogAnno;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.RandomUtil;
import com.yomahub.tlog.context.TLogContext;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * @author xiaoge
 * @description
 * @date 2023-10-16 09:29
 */
@Slf4j
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class LogAopUtil {
    /**
     * 请求耗时报警时间
     */
    public static final Logger logger = LoggerFactory.getLogger("RECORDLogger");


    @SneakyThrows
    public static Object write(ProceedingJoinPoint point) {

        Object target = point.getTarget();

        String className = target.getClass().getName();
        Object[] args = point.getArgs();

        Object proceed = null;
        Signature signature = point.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;

        Method method = methodSignature.getMethod();
        NotWriteLogAnno notWriteLogAnno = method.getAnnotation(NotWriteLogAnno.class);
        if ((notWriteLogAnno != null && notWriteLogAnno.excludeAll()) || CharSequenceUtil.equals(method.getName(), "error") || CharSequenceUtil.contains(className, "kotime")) {
            return point.proceed(args);
        }


        String[] parameterNames = methodSignature.getParameterNames();
        Map<String, Object> paramMap = new HashMap<>();
        int length = parameterNames.length;
        for (int i = 0; i < length; i++) {
            paramMap.put(parameterNames[i], args[i]);
        }
        long l1 = System.currentTimeMillis();

        String s = RandomUtil.randomString(6);


        if (notWriteLogAnno != null && notWriteLogAnno.notWritAllParam()) {
            // 不记录入参

        } else {
            if (notWriteLogAnno != null) {
                String[] paramsExclude = notWriteLogAnno.paramsExclude();
                for (String p : paramsExclude) {
                    paramMap.remove(p);
                }
            }
            String jsonString = JsonUtil.toJSONString(paramMap);
            logger.info(" {} 入参   类:  {} 方法:  {} 参数:  {}", s, className, method.getName(), jsonString);
        }

        proceed = point.proceed(args);
        if (proceed instanceof R<?> r) {
            r.setTraceId(TLogContext.getTraceId());
        }
        if (notWriteLogAnno != null && !notWriteLogAnno.printResultLog()) {
            return proceed;
        }


        long l2 = System.currentTimeMillis();

        String jsonString = JsonUtil.toJSONString(proceed);
        logger.info("{} 返回日志 类：{} 方法：{} 结果：{} 响应时间:{}", s, className, method.getName(), jsonString, l2 - l1);

        return proceed;

    }

}

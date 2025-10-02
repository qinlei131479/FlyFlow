package cc.flyflow.server.config;

import cc.flyflow.biz.utils.ApiLogUtil;
import cc.flyflow.inner.api.config.log.ApiLogAnno;
import cc.flyflow.inner.api.utils.UserUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.yomahub.tlog.context.TLogContext;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

@Aspect
@Slf4j
@Component
public class ApiLogAop {

    @Around("@annotation(cc.flyflow.inner.api.config.log.ApiLogAnno)")
    @SneakyThrows
    public Object writeLog(ProceedingJoinPoint point) {
        try {
            Object[] args = point.getArgs();

            Signature signature = point.getSignature();
            MethodSignature methodSignature = (MethodSignature) signature;

            Method method = methodSignature.getMethod();
            ApiLogAnno apiLogAnno = method.getAnnotation(ApiLogAnno.class);

            String title = apiLogAnno.title();

            String currentUserId = UserUtil.getCurrentUserId();


            String[] parameterNames = methodSignature.getParameterNames();
            Map<String, Object> paramMap = new HashMap<>();
            int length = parameterNames.length;
            for (int i = 0; i < length; i++) {
                paramMap.put(parameterNames[i], args[i]);
            }


            // 表达式解析器
            ExpressionParser parser = new SpelExpressionParser();

            // 开始准备表达式运行环境
            EvaluationContext ctx = new StandardEvaluationContext();
            for (Map.Entry<String, Object> stringObjectEntry : paramMap.entrySet()) {
                ctx.setVariable(stringObjectEntry.getKey(), stringObjectEntry.getValue());

            }
            String flowId = null;
            if (CharSequenceUtil.isNotBlank(apiLogAnno.flowId())) {
                // 解析出一个表达式
                Expression expression = parser.parseExpression(apiLogAnno.flowId());
                flowId = expression.getValue(ctx, String.class);
            }

            String processInstanceId = null;
            if (CharSequenceUtil.isNotBlank(apiLogAnno.processInstanceId())) {
                // 解析出一个表达式
                Expression expression = parser.parseExpression(apiLogAnno.processInstanceId());
                processInstanceId = expression.getValue(ctx, String.class);
            }

            String nodeId = null;
            if (CharSequenceUtil.isNotBlank(apiLogAnno.nodeId())) {
                // 解析出一个表达式
                Expression expression = parser.parseExpression(apiLogAnno.nodeId());
                nodeId = expression.getValue(ctx, String.class);
            }

            String taskId = null;
            if (CharSequenceUtil.isNotBlank(apiLogAnno.taskId())) {
                // 解析出一个表达式
                Expression expression = parser.parseExpression(apiLogAnno.taskId());
                taskId = expression.getValue(ctx, String.class);
            }


            String uniqueId = null;
            if (CharSequenceUtil.isNotBlank(apiLogAnno.uniqueId())) {
                // 解析出一个表达式
                Expression expression = parser.parseExpression(apiLogAnno.uniqueId());
                uniqueId = expression.getValue(ctx, String.class);
            }

            String desc = "";
            if (CharSequenceUtil.isNotBlank(apiLogAnno.desc())) {
                // 解析出一个表达式
                Expression expression = parser.parseExpression(apiLogAnno.desc());
                desc = expression.getValue(ctx, String.class);
            }


            //记录日志
            ApiLogUtil.write(new ApiLogUtil.WriteApiLogParam(flowId, processInstanceId, nodeId, currentUserId, taskId, uniqueId, title, desc, null));
            Object proceeded = point.proceed(args);
            //接口请求成功了
            ApiLogUtil.updateResult(TLogContext.getTraceId(), true);
            return proceeded;
        } catch (Throwable throwable) {
            //异常了

            ApiLogUtil.updateResult(TLogContext.getTraceId(), false);

            throw throwable;
        }
    }

}

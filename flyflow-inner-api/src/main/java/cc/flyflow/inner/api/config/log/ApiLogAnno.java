package cc.flyflow.inner.api.config.log;

import java.lang.annotation.*;

/**
 * 记录业务日志的注解
 *
 * @author xiaoge
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ApiLogAnno {

    //标题
    String title() default "";

    //描述
    String desc() default "";

    //流程id
    String flowId() default "";

    String uniqueId() default "";

    //流程实例id
    String processInstanceId() default "";

    String nodeId() default "";

    //任务id
    String taskId() default "";

    //手机号
    String phone() default "";

}

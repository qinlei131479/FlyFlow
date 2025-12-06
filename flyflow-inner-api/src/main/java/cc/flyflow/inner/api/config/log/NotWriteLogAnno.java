package cc.flyflow.inner.api.config.log;

import java.lang.annotation.*;

/**
 * 日志打印注解
 * 添加到controller方法上
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface NotWriteLogAnno {
    /**
     * 不记录入参和出参
     * @return
     */
    boolean excludeAll() default false;


    //所有的入参字段都不记录日志
    boolean notWritAllParam() default true;

    //排除记录日志的字段
    String[] paramsExclude() default {};

    /**
     * 是否打印返回值
     *
     * @return
     */
    boolean printResultLog() default true;
}

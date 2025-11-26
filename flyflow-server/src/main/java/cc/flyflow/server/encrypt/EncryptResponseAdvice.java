package cc.flyflow.server.encrypt;

import cc.flyflow.inner.api.annos.WebResponseEncrypt;
import cc.flyflow.inner.api.utils.EncryptUtil;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.annotation.AnnotationUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/8/8 0:09
 */
@RestControllerAdvice
@Slf4j
@ConditionalOnExpression("#{environment['request-encrypt.enable']!=null && environment['request-encrypt.enable']}")
public class EncryptResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter methodParameter, Class<? extends HttpMessageConverter<?>> aClass) {

        return true;
    }


    /**
     * 返回结果加密
     *
     * @param obj                接口返回的对象
     * @param methodParameter    method
     * @param mediaType          mediaType
     * @param aClass             HttpMessageConverter class
     * @param serverHttpRequest  request
     * @param serverHttpResponse response
     * @return obj
     */
    @Override
    public Object beforeBodyWrite(Object obj, MethodParameter methodParameter, MediaType mediaType, Class<?
            extends HttpMessageConverter<?>> aClass, ServerHttpRequest serverHttpRequest, ServerHttpResponse serverHttpResponse) {

        boolean b = AnnotationUtil.hasAnnotation(methodParameter.getAnnotatedElement(), WebResponseEncrypt.class);

        log.info("{} 是否有注解{}：{}",methodParameter.getMethod().getName(),"WebResponseEncrypt",b);
        // 方法或类上有注解
        if (b&& obj instanceof R) {
            // 这里假设已经定义好返回的model就是Result
            {
                R r = (R) obj;
                try {
                    Object data = r.getData();
                    if (data == null) {
                        return r;
                    }


                    String s = EncryptUtil.encrypt(JsonUtil.toJSONString(data));
                    r.setData(s);
                    // 7、返回
                    return r;
                } catch (Exception e) {
                    log.error("加密失败：", e);
                }
            }
        }
        return obj;
    }
}

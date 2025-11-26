package cc.flyflow.server.config.exception;

import cc.flyflow.outer.api.constants.ResultCode;
import cc.flyflow.outer.api.constants.StringPool;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.exception.LoginExpiredException;
import cc.flyflow.outer.api.exception.NotFoundExecUserException;
import cc.flyflow.outer.api.exception.WebVersionLowException;
import cn.hutool.core.util.StrUtil;
import com.yomahub.tlog.context.TLogContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * @author xiaoge
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(org.flowable.common.engine.api.FlowableException.class)
    public R<Object> flowableExceptionHandler(org.flowable.common.engine.api.FlowableException e) {
        log.error("FlowableException：", e);

        Throwable cause = e.getCause();
        if (cause != null) {
            String localizedMessage = cause.getLocalizedMessage();
            if (localizedMessage != null && StrUtil.startWith(localizedMessage, NotFoundExecUserException.class.getCanonicalName())) {
                R<Object> fail = R.fail(StrUtil.subAfter(localizedMessage, StringPool.COLON, false));
                fail.setTraceId(TLogContext.getTraceId());
                return fail;
            }
        }
        R<Object> fail = R.fail(e.getMessage());
        fail.setTraceId(TLogContext.getTraceId());

        return fail;
    }

    @ExceptionHandler(BusinessException.class)
    public R<Object> businessExceptionHandler(BusinessException e) {
        log.error("BusinessException：", e);
        R<Object> fail = R.fail(e.getMessage());
        fail.setTraceId(TLogContext.getTraceId());

        return fail;
    }

    @ExceptionHandler(WebVersionLowException.class)
    public R<Object> webVersionLowExceptionHandler(WebVersionLowException e) {
        R<Object> fail = R.fail(e.getMessage());
        fail.setTraceId(TLogContext.getTraceId());

        return fail;
    }

    @ExceptionHandler(LoginExpiredException.class)
    public R<Object> loginExpiredExceptionHandler(LoginExpiredException e) {
        R<Object> fail = R.fail(e.getMessage());
        fail.setCode(e.getCode());
        fail.setTraceId(TLogContext.getTraceId());
        return fail;

    }

    @ExceptionHandler(cn.dev33.satoken.exception.NotPermissionException.class)
    public R<Object> notPermissionExceptionHandler(cn.dev33.satoken.exception.NotPermissionException e) {
        R<Object> fail = R.fail(e.getMessage());
        fail.setCode(ResultCode.NOT_PERMISSION.getValue());
        fail.setTraceId(TLogContext.getTraceId());
        return fail;

    }

    @ExceptionHandler(java.lang.RuntimeException.class)
    public R<Object> runtimeExceptionHandler(RuntimeException e) {
        log.error("RuntimeException：", e);
        R<Object> fail = R.fail(e.getMessage());
        fail.setTraceId(TLogContext.getTraceId());
        return fail;

    }

    /**
     * 参数校验
     *
     * @param e
     * @return
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Object> paramCheckExceptionHandler(MethodArgumentNotValidException e) {
        log.error("MethodArgumentNotValidException：", e);

        String s = e.getBindingResult().getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining("; "));
        R<Object> fail = R.fail(s);
        fail.setTraceId(TLogContext.getTraceId());
        return fail;

    }
}

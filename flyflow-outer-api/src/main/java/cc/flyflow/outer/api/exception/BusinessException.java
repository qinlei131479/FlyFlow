package cc.flyflow.outer.api.exception;

import cc.flyflow.outer.api.constants.ResultCode;
import lombok.Getter;


@Getter
public class BusinessException extends RuntimeException {
    private final int code;


    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.EXCEPTION.getValue();
    }

    public BusinessException(String message, int code) {
        super(message);
        this.code = code;
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getLabel());
        this.code = resultCode.getValue();
    }
}



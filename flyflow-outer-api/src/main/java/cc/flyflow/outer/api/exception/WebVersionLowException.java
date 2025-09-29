package cc.flyflow.outer.api.exception;

import cc.flyflow.outer.api.constants.ResultCode;
import lombok.Getter;


@Getter
public class WebVersionLowException extends RuntimeException {
    private final int code;


    public WebVersionLowException(String message) {
        super(message);
        this.code = ResultCode.EXCEPTION.getValue();
    }

    public WebVersionLowException(String message, int code) {
        super(message);
        this.code = code;
    }

    public WebVersionLowException(ResultCode resultCode) {
        super(resultCode.getLabel());
        this.code = resultCode.getValue();
    }
}



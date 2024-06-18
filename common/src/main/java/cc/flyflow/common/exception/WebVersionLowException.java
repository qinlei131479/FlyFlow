package cc.flyflow.common.exception;

import lombok.Getter;


@Getter
public class WebVersionLowException extends RuntimeException {
    private final int code;


    public WebVersionLowException(String message) {
        super(message);
        this.code = ResultCode.EXCEPTION.getCode();
    }

    public WebVersionLowException(String message, int code) {
        super(message);
        this.code = code;
    }
    public WebVersionLowException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.code = resultCode.getCode();
    }
}



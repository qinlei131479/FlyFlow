package cc.flyflow.outer.api.exception;

import cc.flyflow.outer.api.constants.ResultCode;
import lombok.Getter;


@Getter
public class NotFoundExecUserException extends RuntimeException {
    private final int code;


    public NotFoundExecUserException(String message) {
        super(message);
        this.code = ResultCode.EXCEPTION.getValue();
    }

    public NotFoundExecUserException(String message, int code) {
        super(message);
        this.code = code;
    }

    public NotFoundExecUserException(ResultCode resultCode) {
        super(resultCode.getLabel());
        this.code = resultCode.getValue();
    }
}



package cc.flyflow.outer.api.dto;

import cc.flyflow.outer.api.exception.BusinessException;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.Data;

/**
 * 结果类
 * 统一返回值
 *
 * @param <T> 数据对象
 * @author xiaoge
 */
@Data
public class R<T> {

    /**
     * 链路id
     */
    private String traceId;

    /**
     * 是否请求成功
     */
    private boolean ok;
    /**
     * 结果码
     */
    private Integer code;
    /**
     * 提示消息
     */
    private String msg = "业务处理成功";
    /**
     * 数据
     */
    private T data;

    public static <T> R<T> success() {
        R<T> r = new R<>();
        r.setOk(true);
        return r;
    }

    public static <T> R<T> success(T data) {
        R<T> r = new R<>();
        r.setOk(true);
        r.setData(data);
        return r;
    }

    public static <T> R<T> fail(String msg) {
        R<T> r = new R<>();
        r.setOk(false);
        r.setMsg(msg);
        return r;
    }

    public static <T> R<T> fail(int code, String msg) {
        R<T> r = fail(msg);
        r.setCode(code);
        return r;
    }

    public static <T> R<T> fail(String msg, Object... params) {
        R<T> r = new R<>();
        r.setOk(false);
        r.setMsg(CharSequenceUtil.format(msg, params));
        return r;
    }

    public static <T> R<T> success(T data, String msg) {
        R<T> r = new R<>();
        r.setOk(true);
        r.setData(data);
        r.setMsg(msg);
        return r;
    }

    public T  checkOk() {
        if (!ok) {
            throw new BusinessException(msg);
        }

        return this.getData();
    }
}

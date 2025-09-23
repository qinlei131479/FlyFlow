package cc.flyflow.common.dto;

import cn.hutool.core.util.StrUtil;
import lombok.Data;

import java.io.Serializable;

/**
 * 结果类
 * 统一返回值
 *
 * @author zhj
 * @param <T> 数据对象
 */
@Data
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;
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

    public static R<Object> success() {
        R<Object> r = new R<>();
        r.setOk(true);
        return r;
    }

    public static <T> R<T> success(T data) {
        R<T> r = new R<T>();
        r.setOk(true);
        r.setData(data);
        return r;
    }

    public static R fail(String msg) {
        R<?> r = new R<>();
        r.setOk(false);
        r.setMsg(msg);
        return r;
    }
    public static R fail(int code,String msg) {
        R<?> r = new R<>();
        r.setOk(false);
        r.setMsg(msg);
        r.setCode(code);
        return r;
    }

    public static R fail(String msg,Object ...params) {
        R<?> r = new R<>();
        r.setOk(false);
        r.setMsg(StrUtil.format(msg,params));
        return r;
    }

    public static <T> R<T> success(T data, String msg) {
        R<T> r = new R<T>();
        r.setOk(true);
        r.setData(data);
        r.setMsg(msg);
        return r;
    }
}

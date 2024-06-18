package cc.flyflow.common.exception;

import cc.flyflow.common.constants.IBaseEnum;
import cc.flyflow.common.utils.JsonUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;



@AllArgsConstructor
public enum ResultCode implements IBaseEnum<Integer> {

    EXCEPTION(500, "系统异常"),
    LOGIN_USER_NOTFOUND(400, "用户不存在"),

    LOGIN_USER_FAIL(401, "用户名或密码错误"),
    WEB_VERSION_LOW(403, "前端版本较低，请刷新浏览器缓存"),
    TOKEN_EXPIRED(402, "登录失效"),
    TENANT_FORBIDDEN(410, "当前租户已被禁止"),
    NOT_PERMISSION(411, "没有权限"),
    ;

    @Getter
    private Integer value;

    @Getter
    private String label;

    @Override
    public String toString() {
        return JsonUtil.toJSONString(this);
    }
}

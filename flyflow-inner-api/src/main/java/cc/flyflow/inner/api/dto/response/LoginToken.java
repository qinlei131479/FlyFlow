package cc.flyflow.inner.api.dto.response;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @className: LoginToken
 * @author: xiaoge
 * @date: 2025/9/22 9:58
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class LoginToken {

    /**
     * 登录token
     */
    private String tokenValue;
    /**
     * token名称
     */
    private String tokenName;
    /**
     * 租户id
     */
    private String tenantId;


}

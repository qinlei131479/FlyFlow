package cc.flyflow.biz.vo.auth;

import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/10/18 11:25
 */
@Data
public class LoginToken  {

    /**
     * 登录token
     */
    private String tokenValue;
    /**
     * 租户id
     */
    private String tenantId;




}

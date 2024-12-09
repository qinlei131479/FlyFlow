package cc.flyflow.biz.vo.auth;

import lombok.Data;

import java.util.Set;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/10/18 11:25
 */
@Data
public class LoginTokenV1 extends LoginToken {
    /**
     * 头像地址
     */
    private String avatar;
    /**
     * 用户姓名
     */
    private String nickname;

    /**
     * 登录token
     */
    private String username;
    /**
     * 租户id
     */
    private String tenantId;


    private String accessToken;
    private String userId;


    private Set<String> roles;
    private Set<String> permissions;


}

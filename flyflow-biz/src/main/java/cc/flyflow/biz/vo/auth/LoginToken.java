package cc.flyflow.biz.vo.auth;

import cn.dev33.satoken.stp.SaTokenInfo;
import lombok.Data;

import java.util.Set;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/10/18 11:25
 */
@Data
public class LoginToken extends SaTokenInfo {
    /**
     * 头像地址
     */
    private String avatarUrl;
    /**
     * 用户姓名
     */
    private String name;

    /**
     * 登录token
     */
    private String phone;
    /**
     * 租户id
     */
    private String tenantId;




    private Set<String> roles;
    private Set<String> permissions;


}

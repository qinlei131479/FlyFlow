package cc.flyflow.biz.vo.auth;

import lombok.Data;

import java.util.Set;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/12/1 2:07
 */
@Data
public class UserLoginDetail {

    private String avatar;
    private String realName;
    private Set<String> roles;
    private Set<String> perms;
    private String userId;
    private String username;

}

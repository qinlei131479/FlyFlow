package cc.flyflow.common.dto.third.auth;

import lombok.Data;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/10/21 21:53
 */
@Data
public class AutoLoginDto {
    /**
     * 登录用户id
     */
    private String userId;
    /**
     * 登录token
     */
    private String token;
    /**
     * 登录id
     */
    private String loginId;

    /**
     * 此次登录的客户端设备类型
     */
    public String device;
}

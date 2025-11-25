package cc.flyflow.inner.api.dto.response;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @className: UserDto
 * @author: xiaoge
 * @date: 2025/9/22 9:57
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode
public class LoginUserDto {
    /**
     * 用户id
     */
    private String id;
    /**
     * 用户密钥
     */
    private String passwordKey;
}

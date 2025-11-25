package cc.flyflow.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @className: LoginDto
 * @author: xiaoge
 * @date: 2025/9/22 9:24
 * @Version: 1.0
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class LoginDto {

    /**
     * 验证码
     */

    @Schema(description = "验证码")
    private String verifyCode;
    /**
     * 验证码key
     */

    @Schema(description = "验证码key")
    private String verifyCodeKey;

    private String phone;
    private String password;
}

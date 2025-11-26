package cc.flyflow.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 验证码响应对象
 *
 * @author xiaoge
 * @since 2023/03/24
 */

@Schema(description = "验证码响应对象")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaptchaResult {
    /**
     * 验证码关联key
     */

    @Schema(description = "验证码关联key")
    private String verifyCodeKey;
    /**
     * 图片base64
     */

    @Schema(description = "图片base64")
    private String verifyCodeBase64;

}

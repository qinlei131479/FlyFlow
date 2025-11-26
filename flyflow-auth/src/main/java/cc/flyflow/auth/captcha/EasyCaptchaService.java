package cc.flyflow.auth.captcha;


import cc.flyflow.auth.config.CaptchaConfig;
import cc.flyflow.auth.dto.response.CaptchaResult;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cn.hutool.core.util.IdUtil;
import com.wf.captcha.base.Captcha;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * EasyCaptcha 业务类
 *
 * @author xiaoge
 * @since 2023/03/24
 */
@Component
@RequiredArgsConstructor
public class EasyCaptchaService {


    private final EasyCaptchaProducer easyCaptchaProducer;

    private final StringRedisTemplate stringRedisTemplate;

    private final CaptchaConfig captchaConfig;

    /**
     * 获取验证码
     *
     * @return
     */
    public R<CaptchaResult> getCaptcha() {
        // 获取验证码
        Captcha captcha = easyCaptchaProducer.getCaptcha();
        // 验证码文本
        String captchaText = captcha.text();
        // 验证码图片Base64字符串
        String captchaBase64 = captcha.toBase64();

        // 验证码文本缓存至Redis，用于登录校验
        String verifyCodeKey = IdUtil.fastSimpleUUID();
        stringRedisTemplate.opsForValue().set(FlyFlowConstant.RedisKeyClass.VERIFY_CODE_CACHE_PREFIX + verifyCodeKey, captchaText,
                captchaConfig.getTtl(), TimeUnit.SECONDS);

        CaptchaResult build = CaptchaResult.builder()
                .verifyCodeKey(verifyCodeKey)
                .verifyCodeBase64(captchaBase64)
                .build();
        return R.success(build);
    }

}

package cc.flyflow.auth.controller;

import cc.flyflow.auth.captcha.EasyCaptchaService;
import cc.flyflow.auth.dto.request.LoginDto;
import cc.flyflow.auth.dto.response.CaptchaResult;
import cc.flyflow.auth.dto.response.LoginUrlDto;
import cc.flyflow.auth.service.ILoginService;
import cc.flyflow.inner.api.annos.WebRequestDecrypt;
import cc.flyflow.inner.api.annos.WebResponseEncrypt;
import cc.flyflow.inner.api.config.log.NotWriteLogAnno;
import cc.flyflow.inner.api.dto.response.LoginTenantDto;
import cc.flyflow.inner.api.dto.response.LoginToken;
import cc.flyflow.outer.api.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户接口
 */

@Tag(name = "用户接口", description = "用户接口")
@RestController
@RequestMapping(value = {"login"})
public class LoginController {

    @Resource
    private ILoginService loginService;


    @Resource
    private EasyCaptchaService captchaService;

    /**
     * 根据手机号查询租户列表
     *
     * @param phone
     * @return
     */
    @GetMapping("queryTenantListByPhone")
    public R<List<LoginTenantDto>> queryTenantListByPhone(String phone) {
        return loginService.queryTenantListByPhone(phone);
    }

    /**
     * 获取验证码
     *
     * @return
     */

    @Operation(summary = "获取验证码", description = "获取验证码")
    @GetMapping("/captcha")
    @NotWriteLogAnno(printResultLog = false)
    public R<CaptchaResult> getCaptcha() {
        return captchaService.getCaptcha();
    }

    /**
     * 用户登录
     *
     * @param user
     * @return
     */

    @Operation(summary = "用户登录", description = "用户登录")
    @SneakyThrows
    @WebRequestDecrypt
    @WebResponseEncrypt
    @PostMapping("index")
    public R<LoginToken> login(@RequestBody LoginDto user) {

        return loginService.login(user);

    }

    /**
     * h5用户登录
     *
     * @param user
     * @return
     */


    @Operation(summary = "h5用户登录", description = "h5用户登录")
    @SneakyThrows
    @PostMapping("h5")
    @WebRequestDecrypt
    @WebResponseEncrypt
    public R<LoginToken> loginAtH5(@RequestBody LoginDto user) {

        return loginService.loginAtH5(user);

    }

    /**
     * 用户token自动登录
     *
     * @param token
     * @return
     */

    @Operation(summary = "用户token自动登录", description = "用户token自动登录")
    @SneakyThrows
    @GetMapping("token")
    @WebResponseEncrypt
    public R<LoginToken> loginByToken(String token) {

        return loginService.loginByToken(token);

    }

    /**
     * 用户退出登录
     *
     * @return
     */

    @Operation(summary = "用户退出登录", description = "用户退出登录")
    @SneakyThrows
    @PostMapping("logout")
    public R<Object> logout() {
        return loginService.logout();
    }

    /**
     * 钉钉登录
     *
     * @param authCode 授权码
     * @return
     */

    @Operation(summary = "钉钉登录", description = "钉钉登录")
    @GetMapping("/dd")
    @WebResponseEncrypt
    public R<LoginToken> loginAtDingTalk(String authCode) {
        return loginService.loginAtDingTalk(authCode);
    }

    /**
     * 根据不同平台获取登录地址，设计网页登录、钉钉登录
     *
     * @return
     */

    @Operation(summary = "根据不同平台获取登录地址，设计网页登录、钉钉登录", description = "根据不同平台获取登录地址，设计网页登录、钉钉登录")
    @GetMapping("/getLoginUrl")
    public R<LoginUrlDto> getLoginUrl() {
        return loginService.getLoginUrl();
    }

    /**
     * 获取登录参数
     *
     * @return
     */

    @Operation(summary = "获取登录参数", description = "获取登录参数")
    @PostMapping("/getLoginParam")
    @WebRequestDecrypt
    @WebResponseEncrypt
    public R<Object> getLoginParam(@RequestBody Map<String, Object> paramMap) {
        return loginService.getLoginParam(paramMap);
    }


}

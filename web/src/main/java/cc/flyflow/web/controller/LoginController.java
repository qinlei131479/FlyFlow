package cc.flyflow.web.controller;

import cc.flyflow.biz.security.captcha.EasyCaptchaService;
import cc.flyflow.biz.service.ILoginService;
import cc.flyflow.biz.service.IUserBizService;
import cc.flyflow.biz.vo.CaptchaResult;
import cc.flyflow.biz.vo.UserBizVO;
import cc.flyflow.common.config.NotWriteLogAnno;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.TenantDto;
import cn.dev33.satoken.stp.SaTokenInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.SneakyThrows;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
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
    private IUserBizService userBizService;

    @Resource
    private EasyCaptchaService captchaService;

    /**
     * 根据手机号查询租户列表
     *
     * @param phone
     * @return
     */
    @GetMapping("queryTenantListByPhone")
    public R<List<TenantDto>> queryTenantListByPhone(String phone) {
        return userBizService.queryTenantListByPhone(phone);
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
    @PostMapping("login")
    public R login(@RequestBody UserBizVO user) {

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
    @PostMapping("loginAtH5")
    public R<SaTokenInfo> loginAtH5(@RequestBody UserBizVO user) {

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
    @GetMapping("loginByToken")
    public R<SaTokenInfo> loginByToken(String token) {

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
    public R logout() {
        return loginService.logout();
    }

    /**
     * 钉钉登录
     *
     * @param authCode 授权码
     * @return
     */

    @Operation(summary = "钉钉登录", description = "钉钉登录")
    @GetMapping("/loginAtDingTalk")
    public R<SaTokenInfo> loginAtDingTalk(String authCode) {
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
    public R getLoginParam(@RequestBody Map<String, Object> paramMap) {
        return loginService.getLoginParam(paramMap);
    }


}

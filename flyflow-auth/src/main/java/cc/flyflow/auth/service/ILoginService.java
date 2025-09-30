package cc.flyflow.auth.service;

import cc.flyflow.auth.dto.request.LoginDto;
import cc.flyflow.auth.dto.response.LoginUrlDto;
import cc.flyflow.inner.api.dto.response.LoginTenantDto;
import cc.flyflow.inner.api.dto.response.LoginToken;
import cc.flyflow.outer.api.dto.R;

import java.util.List;
import java.util.Map;

public interface ILoginService {

    /**
     * 登录
     *
     * @param userBizVO
     * @return
     */
    R<LoginToken> login(LoginDto userBizVO);

    /**
     * h5登录
     *
     * @param userBizVO
     * @return
     */
    R<LoginToken> loginAtH5(LoginDto userBizVO);

    /**
     * token登录
     *
     * @param token
     * @return
     */
    R<LoginToken> loginByToken(String token);

    /**
     * 退出登录
     *
     * @return
     */
    R<Object> logout();

    /**
     * 钉钉登录
     *
     * @param authCode
     * @return
     */
    R<LoginToken> loginAtDingTalk(String authCode);

    /**
     * 获取登录地址
     *
     * @return
     */
    R<LoginUrlDto> getLoginUrl();

    /**
     * 获取登录参数
     *
     * @return
     */
    R<Object> getLoginParam(Map<String, Object> paramMap);

    /**
     * 根据手机号查询租户列表
     *
     * @param phone
     * @return
     */
    R<List<LoginTenantDto>> queryTenantListByPhone(String phone);


}

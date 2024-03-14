package com.cxygzl.biz.service;

import com.cxygzl.biz.vo.UserBizVO;
import com.cxygzl.common.dto.R;

public interface ILoginService {

    /**
     * 登录
     *
     * @param userBizVO
     * @return
     */
    R login(UserBizVO userBizVO);

    /**
     * h5登录
     * @param userBizVO
     * @return
     */
    R loginAtH5(UserBizVO userBizVO);

    /**
     * token登录
     *
     * @param token
     * @return
     */
    R loginByToken(String token);

    /**
     * 退出登录
     * @return
     */
    R logout();

    /**
     * 钉钉登录
     * @param authCode
     * @return
     */
    R loginAtDingTalk(String authCode);

    /**
     * 获取登录地址
     * @return
     */
    R getLoginUrl();

    /**
     * 获取登录参数
     * @return
     */
    R getLoginParam(String url);



    /**
     * 企业微信登录--根据code登录
     * @param code 企业微信wx.qy.login获取的
     * @return
     */
    R loginAtQyWxMiniAppByCode(String code);


}

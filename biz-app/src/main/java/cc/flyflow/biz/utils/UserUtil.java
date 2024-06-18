package cc.flyflow.biz.utils;

import cc.flyflow.biz.vo.AuthConfiguration;
import cc.flyflow.common.constants.FlyFlowConstant;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/4 17:03
 */
public class UserUtil {

    public static String getCurrentUserId() {

        AuthConfiguration authConfiguration = SpringUtil.getBean(AuthConfiguration.class);
        if (StrUtil.equals(authConfiguration.getType(), FlyFlowConstant.UserAuthType.HEADER)) {
            return ThreadLocalBizUtil.getUserId();
        }
        if (!StpUtil.isLogin()) {
            return null;
        }

        String userId = StpUtil.getLoginIdAsString();
        return userId;
    }

    public static Object getUserIdByToken(String token) {
        return StpUtil.getLoginIdByToken(token);

    }

}

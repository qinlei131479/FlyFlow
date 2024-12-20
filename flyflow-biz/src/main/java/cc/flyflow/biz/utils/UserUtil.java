package cc.flyflow.biz.utils;

import cn.dev33.satoken.stp.StpUtil;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/4 17:03
 */
public class UserUtil {

    public static String getCurrentUserId() {

        String threadUserId = ThreadLocalBizUtil.getUserId();
//        if(StrUtil.isNotBlank(threadUserId)){
//            return threadUserId;
//        }
//        if (!StpUtil.isLogin()) {
//            return null;
//        }
//
//        String userId = StpUtil.getLoginIdAsString();
        return threadUserId;
    }
    public static String getCurrentUserIdWithoutTokenCheck() {

        return ThreadLocalBizUtil.getUserId();

    }

    public static Object getUserIdByToken(String token) {
        return StpUtil.getLoginIdByToken(token);

    }

}

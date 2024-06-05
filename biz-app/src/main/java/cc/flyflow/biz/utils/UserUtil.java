package cc.flyflow.biz.utils;

import cn.dev33.satoken.stp.StpUtil;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/4 17:03
 */
public class UserUtil {

    public static String getCurrentUserId(){
        String userId = StpUtil.getLoginIdAsString();
        return userId;
    }

    public static Object getUserIdByToken(String token){
        return StpUtil.getLoginIdByToken(token);

    }

}

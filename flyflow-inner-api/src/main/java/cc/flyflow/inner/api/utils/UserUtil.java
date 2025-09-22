package cc.flyflow.inner.api.utils;


/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/6/4 17:03
 */
public class UserUtil {

    public static String getCurrentUserId() {

       return ThreadLocalAuthUtil.getUserId();
    }




}

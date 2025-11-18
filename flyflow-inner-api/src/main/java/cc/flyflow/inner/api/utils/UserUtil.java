package cc.flyflow.inner.api.utils;


import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/6/4 17:03
 */
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class UserUtil {

    public static String getCurrentUserId() {

        return ThreadLocalAuthUtil.getUserId();
    }


}

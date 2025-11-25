package cc.flyflow.outer.api.utils;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author xiaoge
 * @version 1.0
 * @date 2024/3/11 22:30
 */
@NoArgsConstructor(force = true, access = AccessLevel.PRIVATE)
public class PlatformUtil {
    /**
     * 判断是否在企微里
     *
     * @param userAgent
     * @return
     */
    public static boolean isWxWork(String userAgent) {
        return CharSequenceUtil.containsIgnoreCase(userAgent, "wxwork");
    }

    /**
     * 判断是否在钉钉里
     *
     * @param userAgent
     * @return
     */
    public static boolean isDingTalk(String userAgent) {
        return CharSequenceUtil.containsIgnoreCase(userAgent, "DingTalk");
    }

    /**
     * 判断是否在飞书里
     *
     * @param userAgent
     * @return
     */
    public static boolean isFeiShu(String userAgent) {
        return CharSequenceUtil.containsIgnoreCase(userAgent, "Lark");
    }
}

package cc.flyflow.plugins.flowable.utils;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author: xiaoge
 * @version 1.0
 * @date 2025/3/19 21:20
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DateUtil {

    public static String buildISO8601BPMN(int value, String valueUnit) {
        if (valueUnit.equals("WD")) {
            //工作日
            return (CharSequenceUtil.format("P{}{}", value, valueUnit));
        } else if (valueUnit.length() == 1) {
            //年月日
            return (CharSequenceUtil.format("P{}{}", value, valueUnit));
        } else {
            //时分秒
            return (CharSequenceUtil.format("PT{}{}", value,
                    CharSequenceUtil.subAfter(valueUnit, "T", true)));

        }

    }

}

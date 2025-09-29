package cc.flyflow.core.utils;

import cn.hutool.core.util.StrUtil;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/3/19 21:20
 */
public class DateUtil {

    public static String buildISO8601BPMN(int value, String valueUnit) {
        if (valueUnit.equals("WD")) {
            //工作日
            return (StrUtil.format("P{}{}", value, valueUnit));
//            userTask.setBusinessCalendarName(ChinaWorkDayBusinessCalendar.NAME);
        } else if (valueUnit.length() == 1) {
            //年月日
            return (StrUtil.format("P{}{}", value, valueUnit));
        } else {
            //时分秒
            return (StrUtil.format("PT{}{}", value,
                    StrUtil.subAfter(valueUnit, "T", true)));

        }

    }

}

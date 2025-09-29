package cc.flyflow.core.flowable;

import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.util.StrUtil;
import org.flowable.common.engine.api.FlowableException;
import org.flowable.common.engine.impl.calendar.BusinessCalendarImpl;
import org.flowable.common.engine.impl.runtime.ClockReader;

import java.time.Period;
import java.util.Date;

/**
 * 配置中国工作日
 *
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/3/17 14:45
 */
public class ChinaWorkDayDurationBusinessCalendar extends BusinessCalendarImpl {
    public static final String NAME = "china-work-day-duration";

    public ChinaWorkDayDurationBusinessCalendar(ClockReader clockReader) {
        super(clockReader);
    }

    @Override
    public Date resolveDuedate(String duedateDescription, int maxIterations) {
        try {
            String duedate = StrUtil.replace(duedateDescription, "W", "");
            Period period = Period.parse(duedate);
            int days = period.getDays();
            Date dueDateOnlyWorkDate = BizHttpUtil.getDueDateOnlyWorkDate(days, null, new Date());
            return dueDateOnlyWorkDate;
        } catch (Exception e) {
            throw new FlowableException("couldn't resolve duedate: " + e.getMessage(), e);
        }
    }
}

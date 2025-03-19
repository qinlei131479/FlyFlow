package cc.flyflow.core.flowable;

import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.FlowableException;
import org.flowable.common.engine.impl.calendar.BusinessCalendarImpl;
import org.flowable.common.engine.impl.calendar.CronExpression;
import org.flowable.common.engine.impl.runtime.ClockReader;

import java.util.Date;

/**
 * 配置中国工作日
 *
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2025/3/17 14:45
 */
@Slf4j
public class ChinaWorkDayCycleBusinessCalendar extends BusinessCalendarImpl {
    public static final String NAME = "china-work-day-cycle";

    public ChinaWorkDayCycleBusinessCalendar(ClockReader clockReader) {
        super(clockReader);
    }

    /**
     * R5/过期时间/重试间隔
     * @param duedateDescription
     * @param maxIterations
     * @return
     */
    @Override
    public Date resolveDuedate(String duedateDescription, int maxIterations) {
        try {
            log.info("过期时间表达式：{},maxIterations:{}",duedateDescription,maxIterations);
            if (duedateDescription != null && duedateDescription.startsWith("R")) {
                Date dateAfter = new DurationHelper(duedateDescription, maxIterations, clockReader).getDateAfter();
                return dateAfter;
            } else {
                CronExpression ce = new CronExpression(duedateDescription, clockReader);
                return ce.getTimeAfter(clockReader.getCurrentTime());
            }

        } catch (Exception e) {
            throw new FlowableException("Failed to parse cron expression: " + duedateDescription, e);
        }

    }

    @Override
    public Boolean validateDuedate(String duedateDescription, int maxIterations, Date endDate, Date newTimer) {
        if (endDate != null) {
            return super.validateDuedate(duedateDescription, maxIterations, endDate, newTimer);
        }
        // end date could be part of the cron expression
        try {
            if (duedateDescription != null && duedateDescription.startsWith("R")) {
                return new DurationHelper(duedateDescription, maxIterations, clockReader).isValidDate(newTimer);
            } else {
                return true;
            }

        } catch (Exception e) {
            throw new FlowableException("Failed to parse cron expression: " + duedateDescription, e);
        }

    }

}

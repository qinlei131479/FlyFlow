package cc.flyflow.plugins.flowable.flowable;

import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.FlowableException;
import org.flowable.common.engine.impl.calendar.BusinessCalendarImpl;
import org.flowable.common.engine.impl.calendar.CronExpression;
import org.flowable.common.engine.impl.runtime.ClockReader;

import java.time.Period;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 配置中国工作日
 *
 * @author: xiaoge
 * @version 1.0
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
     *
     * @param duedateDescription
     * @param maxIterations
     * @return
     */
    @Override
    public Date resolveDuedate(String duedateDescription, int maxIterations) {
        try {
            log.info("过期时间表达式：{},maxIterations:{}", duedateDescription, maxIterations);
            if (duedateDescription != null && duedateDescription.startsWith("R")) {
                //先转换日期

                List<String> expression = Arrays.asList(duedateDescription.split("/"));
                if (expression.size() == 2) {
                    String s = expression.get(1);
                    List<String> split = CharSequenceUtil.split(s, "|");
                    Date date = parseDueDate(split.get(0));
                    log.info("计算的过期日期：{}", DateUtil.formatDateTime(date));
                    return date;
                }


                Date dateAfter =
                        new FlyFlowDurationHelper(duedateDescription, maxIterations,
                                clockReader).getDateAfter();

                log.info("计算下一个过期日期：{}", DateUtil.formatDateTime(dateAfter));
                return dateAfter;
            } else {
                CronExpression ce = new CronExpression(duedateDescription, clockReader);
                return ce.getTimeAfter(clockReader.getCurrentTime());
            }

        } catch (Exception e) {
            throw new FlowableException("Failed to parse cron expression: " + duedateDescription, e);
        }

    }

    protected Date parseDueDate(String expression) throws Exception {
        if (expression.endsWith("WD")) {
            //工作日处理
            String duedate = CharSequenceUtil.replace(expression, "W", "");
            Period period = Period.parse(duedate);
            int days = period.getDays();
            return BizHttpUtil.getDueDateOnlyWorkDate(days, null, null);
        } else {
            org.flowable.common.engine.impl.calendar.DurationHelper dh =
                    new org.flowable.common.engine.impl.calendar.DurationHelper(expression, clockReader);
            return dh.getDateAfter();
        }
    }


}

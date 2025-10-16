package cc.flyflow.core.flowable;


import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.FlowableIllegalArgumentException;
import org.flowable.common.engine.impl.runtime.ClockReader;
import org.flowable.common.engine.impl.util.TimeZoneUtil;
import org.joda.time.DateTimeZone;
import org.joda.time.format.ISODateTimeFormat;

import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.Duration;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Period;
import java.util.*;

/**
 * Helper class for parsing ISO8601 duration format (also recurring) and computing next timer date.
 */
@Slf4j
public class FlyFlowDurationHelper {

    protected static DateFormat DATE_FORMAT = new SimpleDateFormat("EEE MMM dd kk:mm:ss z yyyy");
    protected ClockReader clockReader;
    private Calendar start;
    private Calendar end;
    private Duration period;
    private Duration firstDuration;
    private String periodS;
    private boolean isRepeat;
    private int times;
    private int maxIterations = -1;
    private boolean repeatWithNoBounds;
    private DatatypeFactory datatypeFactory;

    public FlyFlowDurationHelper(String expressionS, int maxIterations, ClockReader clockReader) throws Exception {
        this.clockReader = clockReader;
        this.maxIterations = maxIterations;
        List<String> expression = Arrays.asList(expressionS.split("/"));
        datatypeFactory = DatatypeFactory.newInstance();

        if (expression.size() > 3 || expression.isEmpty()) {
            throw new FlowableIllegalArgumentException("Cannot parse duration");
        }
        if (expression.get(0).startsWith("R")) {
            isRepeat = true;
            times = expression.get(0).length() == 1 ? Integer.MAX_VALUE - 1 : Integer.parseInt(expression.get(0).substring(1));

            if ("R".equals(expression.get(0))) { // R without params
                repeatWithNoBounds = true;
            }

            expression = expression.subList(1, expression.size());
        }

        if (isDuration(expression.get(0))) {
            String s = expression.get(0);
            List<String> split = CharSequenceUtil.split(s, "|");
            period = parsePeriod(split.get(1));
            periodS = split.get(1);
            firstDuration = parsePeriod(split.get(0));
            end = expression.size() == 1 ? null : parseDate(expression.get(1));
        } else {
            start = parseDate(expression.get(0));

            List<String> split = CharSequenceUtil.split(expression.get(1), "|");
            firstDuration = parsePeriod(split.get(0));

            if (isDuration(expression.get(1))) {
                period = parsePeriod(split.get(1));
                periodS = split.get(1);

            } else {
                end = parseDate(expression.get(1));
                period = datatypeFactory.newDuration(end.getTimeInMillis() - start.getTimeInMillis());
            }
            log.info("period={}", period);
        }
        if (start == null) {
            start = clockReader.getCurrentCalendar();
        }

    }

    public FlyFlowDurationHelper(String expressionS, ClockReader clockReader) throws Exception {
        this(expressionS, -1, clockReader);
    }

    public Calendar getStart() {
        return start;
    }

    public Calendar getEnd() {
        return end;
    }

    public Duration getPeriod() {
        return period;
    }

    public boolean isRepeat() {
        return isRepeat;
    }

    public int getTimes() {
        return times;
    }

    public Calendar getCalendarAfter() {
        return getCalendarAfter(clockReader.getCurrentCalendar());
    }

    public Calendar getCalendarAfter(Calendar time) {
        if (isRepeat) {
            return getDateAfterRepeat(time);
        }
        // TODO: is this correct?
        if (end != null) {
            return end;
        }
        return add(start, period);
    }

    public Boolean isValidDate(Date newTimer) {
        return end == null || end.getTime().after(newTimer) || end.getTime().equals(newTimer);
    }

    public Date getDateAfter() {
        Calendar date = getCalendarAfter();

        return date == null ? null : date.getTime();
    }

    private Calendar getDateAfterRepeat(Calendar date) {

        log.info("开始计算重复日期 参数：{} repeatWithNoBounds:{}", DateUtil.formatDateTime(date.getTime()), repeatWithNoBounds);
        Calendar current = TimeZoneUtil.convertToTimeZone(start, date.getTimeZone());


        if (repeatWithNoBounds) {
            //一直循环

            while (current.before(date) || current.equals(date)) { // As long as current date is not past the engine date, we keep looping
                Calendar newTime = add(current, period);
                if (newTime.equals(current) || newTime.before(current)) {
                    break;
                }
                current = newTime;
            }

        } else {
            //有循环次数


            int maxLoops = times;
            if (maxIterations > 0) {
                maxLoops = maxIterations - times;
            }
            log.info("循环次数：{} period:{} firstDuration:{}", maxLoops, period, firstDuration);

            if (CharSequenceUtil.endWith(periodS, "WD")) {
                //工作日
                current = add(current, firstDuration);
                Date workDate = BizHttpUtil.getDueDateOnlyWorkDate(maxLoops, null, current.getTime());
                log.info("工作日循环了{}次，最终计算时间：{}", maxLoops, DateUtil.formatDateTime(workDate));
                Calendar c = Calendar.getInstance();
                c.setTime(workDate);
                return c;

            } else {
                for (int i = 0; i < maxLoops + 1 && !current.after(date); i++) {
                    current = add(current, period);
                    if (i == 0) {
                        current = add(current, firstDuration);
                    }
                    log.info("第{}次循环之后的时间：{}", i, DateUtil.formatDateTime(current.getTime()));
                }
            }


        }
        log.info("最终current={}", DateUtil.formatDateTime(current.getTime()));
        return current.before(date) ? date : TimeZoneUtil.convertToTimeZone(current, clockReader.getCurrentTimeZone());

    }

    protected Calendar add(Calendar date, Duration duration) {
        Calendar calendar = (Calendar) date.clone();
        log.info("计算的开始日期：{}", DateUtil.formatDateTime(date.getTime()));
        log.info("second:{} minute:{} hours:{} days:{} months:{} years:{} sign:{}", duration.getSeconds(),
                duration.getMinutes(),
                duration.getHours(),
                duration.getDays(),
                duration.getMonths(),
                duration.getYears(),
                duration.getSign()
        );


        // duration.addTo does not account for daylight saving time (xerces),
        // reversing order of addition fixes the problem
        calendar.add(Calendar.SECOND, duration.getSeconds() * duration.getSign());
        calendar.add(Calendar.MINUTE, duration.getMinutes() * duration.getSign());
        calendar.add(Calendar.HOUR, duration.getHours() * duration.getSign());
        calendar.add(Calendar.DAY_OF_MONTH, duration.getDays() * duration.getSign());
        calendar.add(Calendar.MONTH, duration.getMonths() * duration.getSign());
        calendar.add(Calendar.YEAR, duration.getYears() * duration.getSign());

        return calendar;
    }

    protected Calendar parseDate(String date) throws Exception {
        Calendar dateCalendar = null;
        try {
            dateCalendar = ISODateTimeFormat.dateTimeParser().withZone(DateTimeZone.forTimeZone(
                    clockReader.getCurrentTimeZone())).parseDateTime(date).toCalendar(null);

        } catch (IllegalArgumentException e) {
            // try to parse a java.util.date to string back to a java.util.date
            dateCalendar = new GregorianCalendar();
            dateCalendar.setTime(DATE_FORMAT.parse(date));
        }

        return dateCalendar;
    }

    protected Duration parsePeriod(String period) throws Exception {
        //WD转D
        if (period.endsWith("WD")) {
            String duedate = CharSequenceUtil.replace(period, "W", "");
            Period p = Period.parse(duedate);
            int days = p.getDays();
//            Date endDate = BizHttpUtil.getDueDateOnlyWorkDate(days, null);
//            long l = DateUtil.betweenDay(new Date(), endDate, true);
//            log.info("结束日期：{} 与当前日期相差天数：{}",DateUtil.formatDateTime(endDate),l);
            return datatypeFactory.newDuration(CharSequenceUtil.format("P{}D", days));

        }
        return datatypeFactory.newDuration(period);
    }

    protected boolean isDuration(String time) {
        return time.startsWith("P");
    }

}

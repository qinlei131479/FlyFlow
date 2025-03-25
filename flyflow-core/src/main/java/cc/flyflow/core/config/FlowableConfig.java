package cc.flyflow.core.config;

import cc.flyflow.core.flowable.ChinaWorkDayCycleBusinessCalendar;
import cc.flyflow.core.flowable.ChinaWorkDayDurationBusinessCalendar;
import org.flowable.common.engine.impl.calendar.CycleBusinessCalendar;
import org.flowable.common.engine.impl.calendar.DueDateBusinessCalendar;
import org.flowable.common.engine.impl.calendar.DurationBusinessCalendar;
import org.flowable.common.engine.impl.calendar.MapBusinessCalendarManager;
import org.flowable.common.engine.impl.util.DefaultClockImpl;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.flowable.spring.boot.EngineConfigurationConfigurer;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/5/19 20:05
 */
@Configuration
public class FlowableConfig implements EngineConfigurationConfigurer<SpringProcessEngineConfiguration> {
    @Override
    public void configure(SpringProcessEngineConfiguration springProcessEngineConfiguration) {
        //全局任务锁  防止集群模式下 同时执行任务
        springProcessEngineConfiguration.getAsyncExecutorConfiguration().setGlobalAcquireLockEnabled(true);
        //初始化时钟
        springProcessEngineConfiguration.setClock(new DefaultClockImpl());
        //修改业务日历
        MapBusinessCalendarManager mapBusinessCalendarManager = new MapBusinessCalendarManager();
        mapBusinessCalendarManager.addBusinessCalendar(DurationBusinessCalendar.NAME,
                new DurationBusinessCalendar(springProcessEngineConfiguration.getClock()));
        mapBusinessCalendarManager.addBusinessCalendar(DueDateBusinessCalendar.NAME,
                new DueDateBusinessCalendar(springProcessEngineConfiguration.getClock()));
        mapBusinessCalendarManager.addBusinessCalendar(CycleBusinessCalendar.NAME,
                new CycleBusinessCalendar(springProcessEngineConfiguration.getClock()));

        mapBusinessCalendarManager.addBusinessCalendar(ChinaWorkDayDurationBusinessCalendar.NAME,
                new ChinaWorkDayDurationBusinessCalendar(springProcessEngineConfiguration.getClock()));
        mapBusinessCalendarManager.addBusinessCalendar(ChinaWorkDayCycleBusinessCalendar.NAME,
                new ChinaWorkDayCycleBusinessCalendar(springProcessEngineConfiguration.getClock()));

        springProcessEngineConfiguration.setBusinessCalendarManager(mapBusinessCalendarManager);
    }
}

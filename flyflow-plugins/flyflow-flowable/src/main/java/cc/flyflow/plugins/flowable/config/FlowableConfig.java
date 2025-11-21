package cc.flyflow.plugins.flowable.config;

import cc.flyflow.plugins.flowable.flowable.ChinaWorkDayCycleBusinessCalendar;
import cc.flyflow.plugins.flowable.flowable.ChinaWorkDayDurationBusinessCalendar;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.flowable.common.engine.impl.calendar.CycleBusinessCalendar;
import org.flowable.common.engine.impl.calendar.DueDateBusinessCalendar;
import org.flowable.common.engine.impl.calendar.DurationBusinessCalendar;
import org.flowable.common.engine.impl.calendar.MapBusinessCalendarManager;
import org.flowable.common.engine.impl.util.DefaultClockImpl;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.flowable.spring.boot.EngineConfigurationConfigurer;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * @author: xiaoge
 * @version 1.0
 * @date 2024/5/19 20:05
 */
@Configuration
public class FlowableConfig implements EngineConfigurationConfigurer<SpringProcessEngineConfiguration> {

    @Resource
    private PlatformTransactionManager platformTransactionManager;
    @Resource
    private SqlSessionFactory sqlSessionFactory;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public void configure(SpringProcessEngineConfiguration springProcessEngineConfiguration) {

        //自定义解析变量
//        springProcessEngineConfiguration.setCustomPreVariableTypes(CollUtil.newArrayList(new ArrayListVariableType(),new FormValueVariableType()));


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

        //事务管理器--添加之后 就统一管理  biz抛出异常会回滚flowable的事务
        springProcessEngineConfiguration.setTransactionManager(platformTransactionManager);
        springProcessEngineConfiguration.setDataSource(sqlSessionFactory.getConfiguration().getEnvironment().getDataSource());

        //设置序列化方式
        springProcessEngineConfiguration.setObjectMapper(objectMapper);
    }
}

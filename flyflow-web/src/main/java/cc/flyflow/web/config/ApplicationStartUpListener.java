package cc.flyflow.web.config;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.utils.ReflectionsCache;
import cc.flyflow.core.flowable.ChinaWorkDayCycleBusinessCalendar;
import cc.flyflow.core.flowable.ChinaWorkDayDurationBusinessCalendar;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.impl.calendar.MapBusinessCalendarManager;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.reflections.Reflections;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

/**
 * 应用启动完成
 */
@Component
@Slf4j
public class ApplicationStartUpListener implements ApplicationListener<ApplicationReadyEvent> {



    @SneakyThrows
    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {

        String packageName = Node.class.getPackage().getName();

        Reflections reflections = new Reflections(packageName);
        ReflectionsCache.setReflections(reflections);
        log.info("应用启动完成");

        //初始化数据
        ApiStrategyFactory.getStrategy().initData();

        //检查是否是mysql8+
        checkIsMysql8Plus();

        //Flowable添加工作日日历配置
        SpringProcessEngineConfiguration springProcessEngineConfiguration = SpringUtil.getBean(SpringProcessEngineConfiguration.class);
        MapBusinessCalendarManager businessCalendarManager = (MapBusinessCalendarManager) springProcessEngineConfiguration.getBusinessCalendarManager();
        businessCalendarManager.addBusinessCalendar(ChinaWorkDayDurationBusinessCalendar.NAME,
                new ChinaWorkDayDurationBusinessCalendar(springProcessEngineConfiguration.getClock()));
        businessCalendarManager.addBusinessCalendar(ChinaWorkDayCycleBusinessCalendar.NAME,
                new ChinaWorkDayCycleBusinessCalendar(springProcessEngineConfiguration.getClock()));
    }

    @Resource
    private DataSource dataSource;

    /**
     * 检查当前数据库是否是mysql8+
     *
     * @return
     */
    @SneakyThrows
    private void checkIsMysql8Plus() {

        try (
                Connection connection = dataSource.getConnection();
        ) {

            DatabaseMetaData metaData = connection.getMetaData();
            String driverName = metaData.getDriverName();
            int driverMajorVersion = metaData.getDriverMajorVersion();
            String driverVersion = metaData.getDriverVersion();
            int driverMinorVersion = metaData.getDriverMinorVersion();

            int databaseMajorVersion = metaData.getDatabaseMajorVersion();
            int databaseMinorVersion = metaData.getDatabaseMinorVersion();

            String databaseProductName = metaData.getDatabaseProductName();
            String databaseProductVersion = metaData.getDatabaseProductVersion();

            log.info("数据库名称：{}",databaseProductName);

            if ((databaseMajorVersion >= 8 && StrUtil.containsAnyIgnoreCase(databaseProductName, "mysql"))||
                    StrUtil.equalsAnyIgnoreCase(databaseProductName,"DM DBMS","Oracle","PostgreSQL")) {
                //判断是否支持数据库层的sql递归
                FlyFlowConstant.supportRecursionAtDb = true;
                log.info("当前数据库支持SQL递归");
            }
        }


    }


}

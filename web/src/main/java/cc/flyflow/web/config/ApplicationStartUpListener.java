package cc.flyflow.web.config;

import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.utils.ReflectionsCache;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.cron.CronUtil;
import cn.hutool.cron.task.Task;
import cn.hutool.log.StaticLog;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 应用启动完成
 */
@Component
@Slf4j
public class ApplicationStartUpListener implements ApplicationListener<ApplicationReadyEvent> {


    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {

        String packageName = Node.class.getPackage().getName();

        Reflections reflections = new Reflections(packageName);
        ReflectionsCache.setReflections(reflections);
        log.info("应用启动完成");

        CronUtil.schedule("*/5 * * * * *", new Task() {
            @Override
            public void execute() {
                int size = TenantUtil.getSize();
                StaticLog.info("租户的集合数量：{}",size);
            }
        });

// 支持秒级别定时任务
        CronUtil.setMatchSecond(true);
        CronUtil.start();

    }



}

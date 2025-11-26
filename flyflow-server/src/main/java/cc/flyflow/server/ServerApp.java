package cc.flyflow.server;

import cc.flyflow.server.config.MyMessageCollector;
import cn.hutool.core.lang.Console;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.audit.AuditManager;
import com.mybatisflex.core.audit.MessageCollector;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@Slf4j
@MapperScan(basePackages = {"cc.flyflow.*.mapper","cc.flyflow.plugins.*.mapper"})
@SpringBootApplication(scanBasePackages = {
        "cc.flyflow.upms",
        "cc.flyflow.server",
        "cc.flyflow.plugins.contract",
        "cc.flyflow.plugins.file",
        "cc.flyflow.plugins.cert",
        "cc.flyflow.biz",
        "cc.flyflow.plugins.flowable",
        "cc.flyflow.inner.api",
        "cc.flyflow.auth",
        "org.resrun.sdk"})

@EnableCaching
@EnableFileStorage
@EnableScheduling
public class ServerApp {
    public static void main(String[] args) throws Exception {

        //开启审计功能
        AuditManager.setAuditEnable(true);

//设置 SQL 审计收集器
        MessageCollector collector = new MyMessageCollector();
        AuditManager.setMessageCollector(collector);


        SpringApplication.run(ServerApp.class, args);
        String port = SpringUtil.getProperty("server.port");
        String name = SpringUtil.getProperty("spring.application.name");
        String str = CharSequenceUtil.format("====================={} 启动成功 端口：{}========================", name, port);
        Console.log(str);
        log.info(str);
    }
}

package cc.flyflow.web;

import cc.flyflow.biz.config.MyMessageCollector;
import cn.hutool.core.lang.Console;
import cn.hutool.core.util.StrUtil;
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
@MapperScan(basePackages = {"cc.flyflow.biz.mapper","cc.flyflow.biz.local.mapper","cc.flyflow.contract.mapper"})
@SpringBootApplication(scanBasePackages = {"cc.flyflow.biz","cc.flyflow.core","cc.flyflow.contract","cc.flyflow.auth","cc.flyflow.web","org.resrun.sdk"})
@EnableCaching
@EnableFileStorage
@EnableScheduling
public class WebApp {
    public static void main(String[] args) throws Exception{

        //开启审计功能
        AuditManager.setAuditEnable(true);

//设置 SQL 审计收集器
        MessageCollector collector = new MyMessageCollector();
        AuditManager.setMessageCollector(collector);


        SpringApplication.run(WebApp.class, args);
        String port = SpringUtil.getProperty("server.port");
        String name = SpringUtil.getProperty("spring.application.name");
        String str = StrUtil.format("====================={} 启动成功 端口：{}========================",name, port);
        Console.log(str);
        log.info(str);
    }
}

package cc.flyflow.web;

import cn.hutool.core.lang.Console;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@Slf4j
@MapperScan(basePackages = {"cc.flyflow.biz.mapper","cc.flyflow.biz.local.mapper"})
@SpringBootApplication(scanBasePackages = {"cc.flyflow.biz","cc.flyflow.core","cc.flyflow.web"})
@EnableCaching
public class WebApp {
    public static void main(String[] args) throws Exception{



        SpringApplication.run(WebApp.class, args);
        String port = SpringUtil.getProperty("server.port");
        String name = SpringUtil.getProperty("spring.application.name");
        String str = StrUtil.format("====================={} 启动成功 端口：{}========================",name, port);
        Console.log(str);
        log.info(str);
    }
}

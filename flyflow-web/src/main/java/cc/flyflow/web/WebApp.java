package cc.flyflow.web;

import cn.hutool.core.lang.Console;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cc.flyflow.core.utils.FlowableAdaptDmDatabaseUtils;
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
    public static void main(String[] args) {


        //-------------初始化达梦
        FlowableAdaptDmDatabaseUtils adaptDmUtils = new FlowableAdaptDmDatabaseUtils();
        //动态修改AbstractEngineConfiguration注入达梦数据库配置，需要在流程引擎配置加载之前完成
        adaptDmUtils.injectDmToProcessEngineConfiguration();
        //拷贝并修改sql脚本文件
        adaptDmUtils.copySqlFiles();
        //拷贝并修改数据库分页语法配置资源文件
        adaptDmUtils.copyPaginationProperties();
        //拷贝并修改Java SPI配置文件
        adaptDmUtils.copyLiquibaseFile();
        //-------------初始化达梦

        SpringApplication.run(WebApp.class, args);
        String port = SpringUtil.getProperty("server.port");
        String name = SpringUtil.getProperty("spring.application.name");
        String str = StrUtil.format("====================={} 启动成功 端口：{}========================",name, port);
        Console.log(str);
        log.info(str);
    }
}

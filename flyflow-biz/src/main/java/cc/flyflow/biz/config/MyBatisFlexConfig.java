package cc.flyflow.biz.config;

import com.mybatisflex.core.audit.*;
import com.mybatisflex.core.table.DynamicTableProcessor;
import com.mybatisflex.core.tenant.TenantFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/6 9:23
 */
@Configuration
public class MyBatisFlexConfig {

    @PostConstruct
    public void init(){
        //开启审计功能
        AuditManager.setAuditEnable(true);

//设置 SQL 审计收集器
        MessageCollector collector = new MyMessageCollector();
        AuditManager.setMessageCollector(collector);
//        MessageReporter reporter = new ConsoleMessageReporter();
//        AuditManager.setMessageReporter(reporter);
    }

    @Bean
    public TenantFactory tenantFactory(){
        TenantFactory tenantFactory = new MyTenantFactory();
        return tenantFactory;
    }
    @Bean
    public DynamicTableProcessor dynamicTableProcessor(){
        DynamicTableProcessor processor = new DynamicTableProcessor() {
            @Override
            public String process(String tableName) {
                return "flyflow_"+tableName;
            }
        };
        return processor;
    }

}

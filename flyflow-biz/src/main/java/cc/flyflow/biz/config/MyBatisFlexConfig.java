package cc.flyflow.biz.config;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.audit.AuditManager;
import com.mybatisflex.core.audit.MessageCollector;
import com.mybatisflex.core.table.DynamicTableProcessor;
import com.mybatisflex.core.tenant.TenantFactory;
import org.apache.ibatis.mapping.DatabaseIdProvider;
import org.apache.ibatis.mapping.VendorDatabaseIdProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.util.Properties;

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
                if(StrUtil.startWith(tableName,"tb_")){
                    return tableName;
                }
                return "flyflow_"+tableName;
            }
        };
        return processor;
    }
    /**
     为了配置管理我把这段代码加入到了 MybatisPlusConfig 中
     */
    @Bean
    public DatabaseIdProvider databaseIdProvider() {
        VendorDatabaseIdProvider databaseIdProvider = new VendorDatabaseIdProvider();
        //TODO  此处注意  定义的value一定要和flowable一致 h2, mysql, oracle, postgres, mssql, db2
        Properties properties = new Properties();
        properties.put("Oracle","oracle");
        properties.put("MySQL","mysql");
        properties.put("PostgreSQL","postgres");
        properties.setProperty("DM DBMS", "dm");
        databaseIdProvider.setProperties(properties);
        return databaseIdProvider;
    }

}

package cc.flyflow.core.config;

import cc.flyflow.common.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.impl.cfg.multitenant.TenantInfoHolder;
import org.flowable.engine.ProcessEngine;
import org.flowable.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.sql.DataSource;
import java.util.Collection;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/4 16:04
 */
//@Component
@Slf4j
public class MultiTenantDataSourceProcessEngineConfiguration extends org.flowable.engine.impl.cfg.multitenant.MultiSchemaMultiTenantProcessEngineConfiguration {

    @Resource
    private DataSource dataSource;

    @PostConstruct
    public void init(){
        log.info("---------init----------");
    }



    public MultiTenantDataSourceProcessEngineConfiguration(TenantInfoHolder tenantInfoHolder) {
        super(tenantInfoHolder);
    }

    @Override
    public ProcessEngine buildProcessEngine() {
        Collection<String> list = getTenantInfoHolder().getAllTenants();
        log.info("注册数据源，租户id列表：{}", JsonUtil.toJSONString(list));
        for (String s : list) {
            super.registerTenant(s,dataSource);
        }
        return super.buildProcessEngine();
    }

    @Override
    public ProcessEngineConfigurationImpl setDatabaseSchemaUpdate(String databaseSchemaUpdate) {
        return super.setDatabaseSchemaUpdate("drop-create");
    }

    @Override
    public ProcessEngineConfigurationImpl setDisableEventRegistry(boolean disableEventRegistry) {
        return super.setDisableEventRegistry(true);
    }
}

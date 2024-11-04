package cc.flyflow.core.config;

import cc.flyflow.core.utils.BizHttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.impl.cfg.multitenant.TenantInfoHolder;

import java.util.Collection;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/4 16:00
 */
//@Component
@Slf4j
public class MultiTenantInfoHolder implements TenantInfoHolder {

    private static ThreadLocal<String> tenantIdLocal=new ThreadLocal<>();

    /**
     * Returns all known tenant identifiers.
     */
    @Override
    public Collection<String> getAllTenants() {
        List<String> list = BizHttpUtil.queryAllTenantIdList();
        return list;
    }

    /**
     * Sets the current tenant identifier.
     *
     * @param tenantid
     */
    @Override
    public void setCurrentTenantId(String tenantid) {
        log.info("工作流设置租户id：{}",tenantid);
        tenantIdLocal.set(tenantid);
    }

    /**
     * Returns the current tenant identifier.
     */
    @Override
    public String getCurrentTenantId() {
        return tenantIdLocal.get();
    }

    /**
     * Clears the current tenant identifier settings.
     */
    @Override
    public void clearCurrentTenantId() {
        tenantIdLocal.remove();
    }
}

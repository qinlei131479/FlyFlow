package cc.flyflow.upms.service;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;

public interface ITenantClearService<T> extends IService<T> {
    /**
     * 清理租户数据
     *
     */
    default void clearTenant() {
        this.remove(QueryWrapper.create());
    }

}

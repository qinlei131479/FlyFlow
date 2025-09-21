package cc.flyflow.inner.api.api;

import cc.flyflow.inner.api.entity.BaseEntity;

/**
 * @className: InsertListernerApi
 * @author: zhj
 * @date: 2025/9/17 23:08
 * @Version: 1.0
 * @description:
 */
public interface MfEntityListenerApi {
    /**
     * 插入
     * @param entity
     */
    void onInsert(Object entity);

    /**
     * 更新
     * @param entity
     */
    void onUpdate(Object entity);

}

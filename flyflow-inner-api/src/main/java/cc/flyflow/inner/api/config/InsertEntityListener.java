package cc.flyflow.inner.api.config;

import cc.flyflow.inner.api.api.MfEntityListenerApi;
import cc.flyflow.inner.api.entity.BaseEntity;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.annotation.InsertListener;

import java.util.Date;
import java.util.Map;

/**
 * 实体插入数据库事件
 *
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/15 14:30
 */
public class InsertEntityListener implements InsertListener {


    /**
     * 新增操作的前置操作。
     *
     * @param entity 实体类
     */
    @Override
    public void onInsert(Object entity) {
        BaseEntity baseEntity = (BaseEntity) entity;
        baseEntity.setCreateTime(new Date());
        baseEntity.setUpdateTime(new Date());

        Map<String, MfEntityListenerApi> entityListenerApiMap = SpringUtil.getBeansOfType(MfEntityListenerApi.class);
        for (Map.Entry<String, MfEntityListenerApi> stringMfEntityListenerApiEntry : entityListenerApiMap.entrySet()) {
            MfEntityListenerApi value = stringMfEntityListenerApiEntry.getValue();
            value.onInsert(entity);
        }



    }
}

package cc.flyflow.biz.config;

import cc.flyflow.biz.entity.BaseEntity;
import com.mybatisflex.annotation.UpdateListener;

import java.util.Date;

/**
 * 实体修改数据库事件
 *
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/15 14:30
 */
public class UpdateEntityListener implements UpdateListener {


    /**
     * 更新操作的前置操作。
     *
     * @param entity 实体类
     */
    @Override
    public void onUpdate(Object entity) {
        BaseEntity baseEntity= (BaseEntity) entity;
        baseEntity.setUpdateTime(new Date());
    }
}

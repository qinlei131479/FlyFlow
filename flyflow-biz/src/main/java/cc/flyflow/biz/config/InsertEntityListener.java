package cc.flyflow.biz.config;

import cc.flyflow.biz.entity.BaseEntity;
import com.mybatisflex.annotation.InsertListener;

import java.util.Date;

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
        BaseEntity baseEntity= (BaseEntity) entity;
        baseEntity.setCreateTime(new Date());
        baseEntity.setUpdateTime(new Date());
    }
}

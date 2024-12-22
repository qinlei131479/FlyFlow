package cc.flyflow.biz.config;

import cc.flyflow.biz.entity.BaseEntity;
import cc.flyflow.common.constants.YesNoEnum;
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
        BaseEntity baseEntity = (BaseEntity) entity;
        baseEntity.setCreateTime(new Date());
        baseEntity.setUpdateTime(new Date());

        //如果是用户对象 默认设置值
        if (entity instanceof cc.flyflow.biz.entity.User) {
            cc.flyflow.biz.entity.User u = (cc.flyflow.biz.entity.User) entity;
            if (u.getQwAccount() == null) {
                u.setQwAccount(YesNoEnum.NO.getValue());
            }
            if (u.getFsAccount() == null) {
                u.setFsAccount(YesNoEnum.NO.getValue());
            }
            if (u.getDdAccount() == null) {
                u.setDdAccount(YesNoEnum.NO.getValue());
            }
        }

    }
}

package cc.flyflow.upms.config;

import cc.flyflow.inner.api.api.FileApi;
import cc.flyflow.inner.api.api.MfEntityListenerApi;
import cc.flyflow.inner.api.entity.BaseEntity;
import cc.flyflow.outer.api.constants.YesNoEnum;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @className: MyBizEntityListener
 * @author: zhj
 * @date: 2025/9/19 10:36
 * @Version: 1.0
 * @description:
 */
@Component
public class MfUpmsEntityListener implements MfEntityListenerApi {
    /**
     * 插入
     *
     * @param entity
     */
    @Override
    public void onInsert(Object entity) {
        BaseEntity baseEntity = (BaseEntity) entity;
        baseEntity.setCreateTime(new Date());
        baseEntity.setUpdateTime(new Date());

        //如果是用户对象 默认设置值
        if (entity instanceof cc.flyflow.upms.entity.User u) {
            if (u.getQwAccount() == null) {
                u.setQwAccount(YesNoEnum.NO.getValue());
            }
            if (u.getFsAccount() == null) {
                u.setFsAccount(YesNoEnum.NO.getValue());
            }
            if (u.getDdAccount() == null) {
                u.setDdAccount(YesNoEnum.NO.getValue());
            }
            //用户没有头像
            if (CharSequenceUtil.isBlank(u.getAvatarUrl())) {
                //自动生成名字头像
                FileApi fileApi = SpringUtil.getBean(FileApi.class);
                String url = fileApi.generateUserNameAvatar(u.getName());
                u.setAvatarUrl(url);
            }
        }
    }

    /**
     * 更新
     *
     * @param entity
     */
    @Override
    public void onUpdate(Object entity) {
        BaseEntity baseEntity = (BaseEntity) entity;
        baseEntity.setUpdateTime(new Date());
        //如果是用户对象 默认设置值
        if (entity instanceof cc.flyflow.upms.entity.User u) {
            //用户没有头像
            if (CharSequenceUtil.isBlank(u.getAvatarUrl()) && CharSequenceUtil.isNotBlank(u.getName())) {
                //自动生成名字头像
                FileApi fileService = SpringUtil.getBean(FileApi.class);
                String url = fileService.generateUserNameAvatar(u.getName());
                u.setAvatarUrl(url);
            }
        }
    }
}

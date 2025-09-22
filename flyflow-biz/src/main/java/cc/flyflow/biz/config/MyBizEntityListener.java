package cc.flyflow.biz.config;

import cc.flyflow.biz.service.IFileService;
import cc.flyflow.common.constants.YesNoEnum;
import cc.flyflow.inner.api.api.MfEntityListenerApi;
import cc.flyflow.inner.api.entity.BaseEntity;
import cn.hutool.core.util.StrUtil;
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
public class MyBizEntityListener implements MfEntityListenerApi {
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
            //用户没有头像
            if(StrUtil.isBlank(u.getAvatarUrl())){
                //自动生成名字头像
                IFileService fileService = SpringUtil.getBean(IFileService.class);
                String url = fileService.generateUserNameAvatar(u.getName()).getData();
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
        BaseEntity baseEntity= (BaseEntity) entity;
        baseEntity.setUpdateTime(new Date());
        //如果是用户对象 默认设置值
        if (entity instanceof cc.flyflow.biz.entity.User) {
            cc.flyflow.biz.entity.User u = (cc.flyflow.biz.entity.User) entity;
            //用户没有头像
            if(StrUtil.isBlank(u.getAvatarUrl())&&StrUtil.isNotBlank(u.getName())){
                //自动生成名字头像
                IFileService fileService = SpringUtil.getBean(IFileService.class);
                String url = fileService.generateUserNameAvatar(u.getName()).getData();
                u.setAvatarUrl(url);
            }
        }
    }
}

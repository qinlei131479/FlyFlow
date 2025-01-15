package cc.flyflow.biz.config;

import cc.flyflow.biz.entity.BaseEntity;
import cc.flyflow.biz.service.IFileService;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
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

package cc.flyflow.biz.api.impl;

import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.third.MessageDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.sync.api.third.MessageApi;
import cc.flyflow.common.sync.api.third.UserApi;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.LOCAL, matchIfMissing = false)
public class LocalApi implements ApiStrategy, InitializingBean {


    /**
     * 初始化数据
     */
    @Override
    public void initData() {

    }

    /**
     * 获取部门的根节点id
     *
     * @return
     */
    @Override
    public String getDeptRootId() {
        String rootId = SpringUtil.getProperty("dept.rootId");

        return rootId;
    }






    /**
     * 根据token获取用户id
     * 处理登录接口请求的
     *
     * @param token
     * @return
     */
    @Override
    public String getUserIdByToken(String token) {
        Object loginIdByToken = UserUtil.getUserIdByToken(token);
        return loginIdByToken == null ? null : loginIdByToken.toString();
    }



    @Autowired(required = false)
    private UserApi userApi;
    @Autowired(required = false)
    private MessageApi messageApi;

    /**
     * 发送消息
     *
     * @param messageDto
     */
    @Override
    public void sendMsg(MessageDto messageDto) {

        String userId = messageDto.getUserId();

        UserDto userDto = this.getUser(userId, TenantUtil.get());
        String phone = userDto.getPhone();

        if (StrUtil.isBlank(phone)) {
            return;
        }
        UserDto startUser = this.getUser(messageDto.getStartUserId(), TenantUtil.get());


        if (userApi != null && messageApi != null) {

            String startUserPhone = startUser.getPhone();

            if (StrUtil.isNotBlank(startUserPhone)) {
                String userIdByPhone = userApi.getUserIdByPhone(startUserPhone);
                if (StrUtil.isNotBlank(userIdByPhone)) {
                    messageDto.setStartUserId(userIdByPhone);
                }
            }
            String userIdByPhone = userApi.getUserIdByPhone(phone);
            if (userIdByPhone != null) {
                messageDto.setUserId(userIdByPhone);
                messageApi.sendMsg(messageDto);
            }

        }


    }


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AppPlatformClass.LOCAL);
    }
}

package cc.flyflow.upms.api.impl;

import cc.flyflow.inner.api.api.FileApi;
import cc.flyflow.inner.api.strategy.ApiStrategy;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.sync.api.third.MessageApi;
import cc.flyflow.outer.api.sync.api.third.UserApi;
import cc.flyflow.outer.api.utils.TenantUtil;
import cc.flyflow.upms.entity.Tenant;
import cc.flyflow.upms.entity.User;
import cc.flyflow.upms.service.ILocalTenantService;
import cc.flyflow.upms.service.ILocalUserService;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author xiaoge
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.LOCAL, matchIfMissing = false)
@RequiredArgsConstructor(onConstructor_ = {@Autowired(required = false)})
public class LocalApi implements ApiStrategy, InitializingBean {

    private final ILocalUserService localUserService;

    @Nullable
    private final UserApi userApi;

    @Nullable
    private final MessageApi messageApi;

    /**
     * 初始化数据
     */
    @Override
    public void initData() {

        ILocalTenantService tenantService = SpringUtil.getBean(ILocalTenantService.class);
        List<Tenant> tenantList = tenantService.list();
        for (Tenant tenant : tenantList) {
            TenantUtil.put(tenant.getTenantId());
            try {
                List<User> userList = localUserService.list(QueryWrapper.create().isNull(User::getAvatarUrl));
                for (User user : userList) {
                    if (CharSequenceUtil.isBlank(user.getAvatarUrl())) {
                        FileApi fileService = SpringUtil.getBean(FileApi.class);
                        String url = fileService.generateUserNameAvatar(user.getName());
                        localUserService.updateChain().set(User::getAvatarUrl, url).eq(User::getId, user.getId()).update();
                    }


                }
            } finally {
                TenantUtil.clear();
            }
        }
    }

    /**
     * 获取部门的根节点id
     *
     * @return
     */
    @Override
    public String getDeptRootId() {
        return SpringUtil.getProperty("dept.rootId");
    }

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

        if (CharSequenceUtil.isBlank(phone)) {
            return;
        }
        UserDto startUser = this.getUser(messageDto.getStartUserId(), TenantUtil.get());


        if (userApi != null && messageApi != null) {

            String startUserPhone = startUser.getPhone();

            if (CharSequenceUtil.isNotBlank(startUserPhone)) {
                String userIdByPhone = userApi.getUserIdByPhone(startUserPhone);
                if (CharSequenceUtil.isNotBlank(userIdByPhone)) {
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

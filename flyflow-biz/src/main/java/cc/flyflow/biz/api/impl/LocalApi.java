package cc.flyflow.biz.api.impl;

import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.biz.convert.DeptConvert;
import cc.flyflow.biz.convert.UserConvert;
import cc.flyflow.biz.local.mapper.DeptMapper;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.service.ICombinationGroupService;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.LOCAL, matchIfMissing = false)
public class LocalApi implements ApiStrategy, InitializingBean {

    @Resource
    private ICombinationGroupService combinationGroupService;

    @Resource
    private ILocalUserRoleService userRoleService;

    @Resource
    private ILocalUserPostService userPostService;

    @Resource
    private ILocalUserLabelService userLabelService;

    @Resource
    private ILocalUserFieldService userFieldService;
    @Resource
    private ILocalUserFieldDataService userFieldDataService;

    @Resource
    private ILocalDeptLeaderService deptLeaderService;

    @Resource
    private ILocalRoleService localRoleService;
    @Resource
    private ILocalPostService localPostService;
    @Resource
    private ILocalDeptService localDeptService;
    @Resource
    private ILocalUserService localUserService;

    @Resource
    private ILocalDeptUserService deptUserService;

    @Value("${login.captcha}")
    private Boolean captcha;


    @Resource
    private ILocalLabelGroupService labelGroupService;

    @Resource
    private ILocalLabelService labelService;
    @Autowired
    private ILocalTenantService localTenantService;
    @Autowired
    private ILocalDictTypeService localDictTypeService;
    @Autowired
    private ILocalDictService localDictService;
    @Autowired
    private DeptMapper deptMapper;

    @Value("${mysql8Plus}")
    private boolean mysql8Plus;


    @Autowired
    private DeptConvert deptConvert;


    @Autowired
    private UserConvert userConvert;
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

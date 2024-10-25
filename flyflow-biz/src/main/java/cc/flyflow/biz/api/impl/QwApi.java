package cc.flyflow.biz.api.impl;

import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.biz.api.QwSyncServiceImpl;
import cc.flyflow.biz.entity.User;
import cc.flyflow.biz.local.service.*;
import cc.flyflow.biz.service.ICombinationGroupService;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.dto.third.MessageDto;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.sync.api.third.LoginApi;
import cc.flyflow.common.sync.api.third.MessageApi;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 企业微信对接api
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.QW)
public class QwApi implements ApiStrategy, InitializingBean {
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

    /**
     * 初始化数据
     */
    @Override
    public void initData() {
        long count = localUserService.count();
        log.info("数据库用户数量：{}", count);
        if (count <= 0) {
            this.loadRemoteData();
        }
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






    @Lazy
    @Resource
    private QwSyncServiceImpl qwSyncService;

    /**
     * 重新拉取数据
     */
    @Override
    public void loadRemoteData() {
        qwSyncService.syncAllData();
    }

    /**
     * 获取登录地址
     *
     * @return
     */
    @Override
    public LoginUrlDto getLoginUrl() {
        return LoginUrlDto.builder().innerUrl(true).url("/wxcplogin").captcha(false).build();
    }

    /**
     * 获取登录参数
     *
     * @return
     */
    @Override
    public Object getLoginParam(Map<String, Object> paramMap) {
        LoginApi bean = SpringUtil.getBean(LoginApi.class);

        return bean.getLoginParam(paramMap);
    }


    /**
     * 发送消息
     *
     * @param messageDto
     */
    @Override
    public void sendMsg(MessageDto messageDto) {
        MessageApi messageApi = SpringUtil.getBean(MessageApi.class);
        messageApi.sendMsg(messageDto);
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
        LoginApi bean = SpringUtil.getBean(LoginApi.class);
        UserDto userDto = bean.getUserDtoByCode(token);
        if (userDto == null) {
            return null;
        }
        String phone = userDto.getPhone();
        if (phone != null) {
            // 获取到手机号了 修改手机号
            localUserService.lambdaUpdate()
                    .set(User::getPhone,userDto.getPhone())
                    .eq(User::getId,userDto.getId())
                    .update(new User());
        }
        return userDto.getId();


    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AppPlatformClass.QW);
    }
}

package cc.flyflow.biz.api.impl;

import cc.flyflow.biz.api.ApiStrategy;
import cc.flyflow.biz.api.DdSyncServiceImpl;
import cc.flyflow.biz.local.service.ILocalUserService;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.LoginUrlDto;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.dto.third.MessageDto;
import cc.flyflow.common.sync.api.third.LoginApi;
import cc.flyflow.common.sync.api.third.MessageApi;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.DD, matchIfMissing = false)
public class DdApi implements ApiStrategy, InitializingBean {
    @Lazy
    @Resource
    private DdSyncServiceImpl ddSyncService;

    @Resource
    private ILocalUserService localUserService;


    /**
     * 初始化数据
     */
    @Transactional
    @Override
    public void initData() {
        long count = localUserService.count();
        log.info("数据库用户数量：{}", count);
        if (count <= 0) {
            this.loadRemoteData();
        }
    }

    /**
     * 初始化部门
     */
    @Transactional
    @Override
    public void loadRemoteDept() {
        ddSyncService.syncDept();
    }

    /**
     * 初始化用户
     */
    @Transactional
    @Override
    public R loadRemoteUser(String phone) {
        if (StrUtil.isNotBlank(phone)) {

            return ddSyncService.syncUser(phone);

        }


        List<DeptDto> deptDtos = loadAllDept(null, null);
        List<String> deptIdList = deptDtos.stream().map(DeptDto::getId).collect(Collectors.toList());
        for (String s : deptIdList) {
            ddSyncService.syncUser(CollUtil.newArrayList(s));

        }


        return R.success();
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
     * 重新拉取数据
     */
    @Transactional
    @Override
    public void loadRemoteData() {
        ddSyncService.syncAllData();
    }

    /**
     * 获取登录地址
     *
     * @return
     */
    @Override
    public LoginUrlDto getLoginUrl() {
        return LoginUrlDto.builder().innerUrl(true).url("/ddlogin").captcha(false).build();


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
        return bean.getUserIdByCode(token);


    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AppPlatformClass.DD);
    }
}

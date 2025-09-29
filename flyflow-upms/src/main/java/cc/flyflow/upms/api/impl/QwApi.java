package cc.flyflow.upms.api.impl;

import cc.flyflow.inner.api.strategy.ApiStrategy;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.sync.api.third.MessageApi;
import cc.flyflow.upms.api.QwSyncServiceImpl;
import cc.flyflow.upms.service.ILocalUserService;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 企业微信对接api
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.QW)
public class QwApi implements ApiStrategy, InitializingBean {

    @Resource
    private ILocalUserService localUserService;
    @Lazy
    @Resource
    private QwSyncServiceImpl qwSyncService;

    /**
     * 初始化数据
     */
    @Transactional
    @Override
    public void initData() {
        long count = localUserService.count();
        log.info("数据库用户数量：{}", count);
        if (count <= 0) {
            ApiStrategyFactory.getStrategy().loadRemoteData();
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
     * 重新拉取数据
     */
    @Transactional
    @Override
    public void loadRemoteData() {
        qwSyncService.syncAllData();
    }

    /**
     * 初始化部门
     */
    @Transactional
    @Override
    public void loadRemoteDept() {
        qwSyncService.syncDept();
    }

    /**
     * 初始化用户
     */
    @Transactional
    @Override
    public R<Object> loadRemoteUser(String phone) {
        if (CharSequenceUtil.isNotBlank(phone)) {

            return qwSyncService.syncUser(phone);
        }
        qwSyncService.syncUser();
        return R.success();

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


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AppPlatformClass.QW);
    }
}

package cc.flyflow.upms.api.impl;

import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cc.flyflow.outer.api.dto.third.MessageDto;
import cc.flyflow.outer.api.sync.api.third.MessageApi;
import cc.flyflow.inner.api.strategy.ApiStrategy;
import cc.flyflow.upms.api.FsSyncServiceImpl;
import cc.flyflow.upms.service.ILocalUserService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@ConditionalOnProperty(name = "api.ori", havingValue = FlyFlowConstant.AppPlatformClass.FS, matchIfMissing = false)
public class FsApi implements ApiStrategy, InitializingBean {
    @Lazy
    @Resource
    private FsSyncServiceImpl fsSyncService;

    @Resource
    private ILocalUserService localUserService;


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
        return  SpringUtil.getProperty("dept.rootId");
    }


    /**
     * 重新拉取数据
     */
    @Override
    public void loadRemoteData() {
        fsSyncService.syncAllData();
    }

    /**
     * 初始化用户
     *
     * @param phone
     */
    @Override
    public R<Object> loadRemoteUser(String phone) {
        if (CharSequenceUtil.isNotBlank(phone)) {

            return fsSyncService.syncUser(phone);

        }
        List<DeptDto> deptDtos = loadAllDept(null, null);
        List<String> deptIdList = deptDtos.stream().map(DeptDto::getId).toList();
        for (String s : deptIdList) {
            fsSyncService.syncUser(CollUtil.newArrayList(s));
        }
        return R.success();
    }

    /**
     * 初始化部门
     */
    @Override
    public void loadRemoteDept() {
        fsSyncService.syncDept();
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
        afterPropertiesSet(FlyFlowConstant.AppPlatformClass.FS);
    }
}

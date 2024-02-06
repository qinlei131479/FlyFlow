package com.cxygzl.biz.service.impl;

import com.cxygzl.biz.entity.ProcessStarter;
import com.cxygzl.biz.mapper.ProcessStarterMapper;
import com.cxygzl.biz.service.IClearService;
import com.cxygzl.biz.service.IProcessStarterService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 流程发起人 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-30
 */
@Service
public class ProcessStarterServiceImpl extends ServiceImpl<ProcessStarterMapper, ProcessStarter> implements IProcessStarterService, IClearService {

    /**
     * 清理数据
     *
     * @param uniqueId      流程唯一id
     * @param flowIdList    process表 流程id集合
     * @param processIdList process表的注解id集合
     * @param tenantId      租户id
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<Long> processIdList, String tenantId) {

        this.lambdaUpdate()
                .in(ProcessStarter::getProcessId, processIdList)
                .eq(ProcessStarter::getTenantId, tenantId)
                .remove();
    }
}

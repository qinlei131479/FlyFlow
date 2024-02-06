package com.cxygzl.biz.service.impl;

import com.cxygzl.biz.entity.ProcessSubProcess;
import com.cxygzl.biz.mapper.ProcessSubProcessMapper;
import com.cxygzl.biz.service.IClearService;
import com.cxygzl.biz.service.IProcessSubProcessService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 流程关联下的子流程 服务实现类
 * </p>
 *
 * @author cxygzl
 * @since 2023-07-11
 */
@Service
public class ProcessSubProcessServiceImpl extends ServiceImpl<ProcessSubProcessMapper, ProcessSubProcess> implements IProcessSubProcessService , IClearService {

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
                .in(ProcessSubProcess::getFlowId, flowIdList)
                .eq(ProcessSubProcess::getTenantId, tenantId)
                .remove();
    }
}

package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessInstanceSequenceRecord;
import cc.flyflow.biz.mapper.ProcessInstanceSequenceRecordMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessInstanceSequenceRecordService;
import cc.flyflow.biz.service.ITenantClearService;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/11/2 23:36
 */
@Service
public class ProcessInstanceSequenceRecordServiceImpl extends ServiceImpl<ProcessInstanceSequenceRecordMapper,
        ProcessInstanceSequenceRecord> implements IProcessInstanceSequenceRecordService, IProcessClearService, ITenantClearService {
    /**
     * 清理流程数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId              租户id
     * @param processInstanceIdList 流程实例id集合
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId, List<String> processInstanceIdList) {
        this.lambdaUpdate()
                .in(CollUtil.isNotEmpty(flowIdList), ProcessInstanceSequenceRecord::getFlowId, flowIdList)
                .in(CollUtil.isNotEmpty(processInstanceIdList),ProcessInstanceSequenceRecord::getProcessInstanceId, processInstanceIdList)
                .eq(ProcessInstanceSequenceRecord::getTenantId, tenantId)
                .remove();
    }

    /**
     * 清理租户数据
     */
    @Override
    public void clearTenant() {
        this.lambdaUpdate().remove();
    }
}

package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessInstanceRecord;
import cc.flyflow.biz.mapper.ProcessInstanceRecordMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cn.hutool.core.collection.CollUtil;
import com.github.yulichang.base.MPJBaseServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 流程记录 服务实现类
 * </p>
 *
 * @author Vincent
 * @since 2023-05-07
 */
@Service
public class ProcessInstanceRecordServiceImpl extends MPJBaseServiceImpl<ProcessInstanceRecordMapper, ProcessInstanceRecord> implements IProcessInstanceRecordService, IProcessClearService {
    /**
     * 根据流程实例id查询流程记录
     *
     * @param processInstanceId 流程实例id
     * @return 流程实例
     */
    @Override
    public ProcessInstanceRecord getByProcessInstanceId(String processInstanceId) {
        return this.lambdaQuery().eq(ProcessInstanceRecord::getProcessInstanceId,processInstanceId).one();
    }

    /**
     * 清理数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId              租户id
     * @param processInstanceIdList
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId, List<String> processInstanceIdList) {




        this.lambdaUpdate()
                .in(CollUtil.isNotEmpty(flowIdList),ProcessInstanceRecord::getFlowId, flowIdList)
                .in(CollUtil.isNotEmpty(processInstanceIdList),ProcessInstanceRecord::getProcessInstanceId, processInstanceIdList)
                .eq(ProcessInstanceRecord::getTenantId, tenantId)
                .remove();
    }

    /**
     * 激活流程实例
     *
     * @param processInstanceId
     */
    @Override
    public void activeProcessInstanceId(String processInstanceId) {
        this.lambdaUpdate()

                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                .set(ProcessInstanceRecord::getSuspend, false)
                .eq(ProcessInstanceRecord::getSuspend, true)
                .update(new ProcessInstanceRecord());
    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     */
    @Override
    public void suspendProcessInstanceId(String processInstanceId) {
        this.lambdaUpdate()

                .eq(ProcessInstanceRecord::getProcessInstanceId, processInstanceId)
                .set(ProcessInstanceRecord::getSuspend, true)
                .eq(ProcessInstanceRecord::getSuspend, false)
                .update(new ProcessInstanceRecord());
    }
}

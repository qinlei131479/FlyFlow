package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessInstanceAssignUserExceptionRecord;
import cc.flyflow.biz.mapper.ProcessInstanceAssignUserExceptionMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessInstanceAssignUserExceptionService;
import cn.hutool.core.collection.CollUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @className: ProcessInstanceAssignUserExceptionServiceImpl
 * @author: xiaoge
 * @date: 2025/7/16 18:30
 * @Version: 1.0
 * @description:
 */
@Service
@Component
public class ProcessInstanceAssignUserExceptionServiceImpl extends ServiceImpl<ProcessInstanceAssignUserExceptionMapper, ProcessInstanceAssignUserExceptionRecord>
        implements IProcessInstanceAssignUserExceptionService, IProcessClearService {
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

        TenantManager.withoutTenantCondition(() -> {
            this

                    .remove(QueryWrapper.create().in(ProcessInstanceAssignUserExceptionRecord::getFlowId, flowIdList, CollUtil.isNotEmpty(flowIdList))
                            .in(ProcessInstanceAssignUserExceptionRecord::getProcessInstanceId, processInstanceIdList, CollUtil.isNotEmpty(processInstanceIdList))
                            .eq(ProcessInstanceAssignUserExceptionRecord::getProcessTenantId, tenantId));
        });
    }
}

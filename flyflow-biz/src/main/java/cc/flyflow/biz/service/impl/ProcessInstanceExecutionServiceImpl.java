package cc.flyflow.biz.service.impl;

import cc.flyflow.biz.entity.ProcessInstanceExecution;
import cc.flyflow.biz.mapper.ProcessInstanceExecutionMapper;
import cc.flyflow.biz.service.IProcessClearService;
import cc.flyflow.biz.service.IProcessInstanceExecutionService;
import cn.hutool.core.collection.CollUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/4/2 14:45
 */
@Service
@Slf4j
public class ProcessInstanceExecutionServiceImpl extends ServiceImpl<ProcessInstanceExecutionMapper,
        ProcessInstanceExecution> implements IProcessInstanceExecutionService, IProcessClearService {
    /**
     * 清理流程数据
     *
     * @param uniqueId              流程唯一id
     * @param flowIdList            process表 流程id集合
     * @param processIdList         process表的注解id集合
     * @param tenantId              租户id
     * @param processInstanceIdList
     */
    @Override
    public void clearProcess(String uniqueId, List<String> flowIdList, List<String> processIdList, String tenantId, List<String> processInstanceIdList) {


        this

                .remove(QueryWrapper.create()  .in(ProcessInstanceExecution::getFlowId, flowIdList,CollUtil.isNotEmpty(flowIdList))
                        .in(ProcessInstanceExecution::getProcessInstanceId,
                                processInstanceIdList,CollUtil.isNotEmpty(processInstanceIdList))
                        .eq(ProcessInstanceExecution::getTenantId, tenantId));
    }
}

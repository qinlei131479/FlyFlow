package cc.flyflow.core.service.impl;

import cc.flyflow.core.utils.FlowableUtils;
import cc.flyflow.inner.api.api.core.ProcessInstanceApi;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.*;
import cc.flyflow.outer.api.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import jakarta.annotation.Resource;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstanceQuery;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.runtime.Execution;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.TaskQuery;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-08 17:30
 */
@Component("processInstanceServiceImplAtCore")
public class ProcessInstanceServiceImpl implements ProcessInstanceApi {

    @Resource
    private RuntimeService runtimeService;

    @Resource
    private TaskService taskService;


    @Resource
    private HistoryService historyService;

    @Resource
    private RepositoryService repositoryService;

    /**
     * 删除流程
     *
     * @param processInstanceParamDto
     * @return
     */
    @Transactional
    @Override
    public R<Object> delete(ProcessInstanceParamDto processInstanceParamDto) {


        List<String> processInstanceIdList = processInstanceParamDto.getProcessInstanceIdList();
//        for (String processInstanceId : processInstanceIdList) {
//            if (runtimeService.createProcessInstanceQuery().processInstanceTenantId(TenantUtil.get()).processInstanceId(processInstanceId).count() > 0) {
//                runtimeService.deleteProcessInstance(processInstanceId, processInstanceParamDto.getReason());
//            }
//        }

        //批量删除
        if (CollUtil.isNotEmpty(processInstanceIdList)) {
            //删除进行中的数据
            runtimeService.bulkDeleteProcessInstances(processInstanceIdList, processInstanceParamDto.getReason());
//            //删除历史数据
//            historyService.bulkDeleteHistoricProcessInstances(processInstanceIdList);
        }
        return R.success();
    }

    /**
     * 查询统计数据
     *
     * @param userId
     * @return
     */
    @Override
    public R<IndexPageStatistics> querySimpleData(String userId) {
        String tenantId = TenantUtil.get();
        TaskQuery taskQuery = taskService.createTaskQuery().taskTenantId(tenantId);

        //待办数量
        long pendingNum = taskQuery.taskAssignee((userId)).count();
        //已完成任务
        HistoricActivityInstanceQuery historicActivityInstanceQuery =
                historyService.createHistoricActivityInstanceQuery().activityTenantId(tenantId);

        long completedNum = historicActivityInstanceQuery.taskAssignee(String.valueOf(userId)).finished().count();


        IndexPageStatistics indexPageStatistics = IndexPageStatistics.builder().pendingNum(pendingNum).completedNum(completedNum).build();

        return R.success(indexPageStatistics);
    }

    /**
     * 查询变量
     *
     * @param paramDto
     * @return
     */
    @Override
    public R<Map<String, Object>> queryVariables(VariableQueryParamDto paramDto) {
        long count =
                runtimeService.createProcessInstanceQuery()
//                        .processInstanceTenantId(TenantUtil.get())
                        .processInstanceId(paramDto.getProcessInstanceId())
                        .count();
        if (count > 0) {

            Map<String, Object> variables = runtimeService.getVariables(paramDto.getProcessInstanceId());


            return R.success(variables);
        }

        List<HistoricVariableInstance> list =
                historyService.createHistoricVariableInstanceQuery().processInstanceId(paramDto.getProcessInstanceId()).list();

        Map<String, Object> variables = new HashMap<>();
        for (HistoricVariableInstance historicVariableInstance : list) {
            variables.put(historicVariableInstance.getVariableName(), historicVariableInstance.getValue());
        }

        return R.success(variables);
    }

    /**
     * 查询进行中的执行变量
     *
     * @param paramDto
     * @param nodeUniqueId
     * @return
     */
    @Override
    public R<Map<String, Object>> queryExecutionVariablesOfProcessing(String processInstanceId, String nodeUniqueId) {
        Execution execution = runtimeService.createExecutionQuery()
                .processInstanceId(processInstanceId)
                .variableValueEquals(FlyFlowConstant.VariableKey.NODE_UNIQUE_ID, nodeUniqueId)
                .singleResult();
        Map<String, Object> variables = runtimeService.getVariables(execution.getId());


        return R.success(variables);
    }

    /**
     * 修改流程变量
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R<Object> editFormValue(TaskParamDto taskParamDto) {
        String processInstanceId = taskParamDto.getProcessInstanceId();
        Map<String, Object> paramMap = taskParamDto.getParamMap();
        if (runtimeService.createProcessInstanceQuery().processInstanceTenantId(TenantUtil.get()).processInstanceId(processInstanceId).count() > 0) {
            runtimeService.setVariables(processInstanceId, paramMap);
        } else {
            return R.fail("流程已结束，不能修改表单");
        }
        return R.success();
    }

    /**
     * 挂起流程实例
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<Object> suspend(String processInstanceId) {

        String tenantId = TenantUtil.get();
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).processInstanceTenantId(tenantId).singleResult();
        if (processInstance == null) {
            return R.fail("流程实例不存在");
        }
        if (processInstance.isSuspended()) {
            return R.fail("当前流程已挂起");
        }
        runtimeService.suspendProcessInstanceById(processInstanceId);
        return R.success();
    }

    /**
     * 激活挂起的流程实例
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<Object> active(String processInstanceId) {
        String tenantId = TenantUtil.get();
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).processInstanceTenantId(tenantId).singleResult();
        if (!processInstance.isSuspended()) {
            return R.fail("当前流程未挂起，无需激活");
        }
        runtimeService.activateProcessInstanceById(processInstanceId);
        return R.success();
    }

    /**
     * 查询流程实例参数
     *
     * @param processInstanceId
     * @param tenantId
     * @return
     */
    @Override
    public R<ProcessInstanceRecordParamDto> queryProcessInstanceRecord(String processInstanceId, String tenantId) {

        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).processInstanceTenantId(tenantId).singleResult();
        if (processInstance != null) {
            String businessStatus = processInstance.getBusinessStatus();
            ProcessInstanceRecordParamDto processInstanceRecordParamDto = new ProcessInstanceRecordParamDto();
            String startUserId = processInstance.getStartUserId();
            processInstanceRecordParamDto.setUserId(startUserId);
            processInstanceRecordParamDto.setFlowId(FlowableUtils.getFlowId(processInstance.getProcessDefinitionId(),
                    tenantId));
//            processInstanceRecordParamDto.setMainDeptId();
            processInstanceRecordParamDto.setProcessInstanceBizKey(processInstance.getBusinessKey());
            processInstanceRecordParamDto.setProcessInstanceId(processInstanceId);
            return R.success(processInstanceRecordParamDto);
        }
        HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery().processInstanceId(processInstanceId).processInstanceTenantId(tenantId).singleResult();
        if (historicProcessInstance != null) {
            ProcessInstanceRecordParamDto processInstanceRecordParamDto = new ProcessInstanceRecordParamDto();
            String startUserId = historicProcessInstance.getStartUserId();
            processInstanceRecordParamDto.setUserId(startUserId);
            processInstanceRecordParamDto.setFlowId(FlowableUtils.getFlowId(historicProcessInstance.getProcessDefinitionId(),
                    tenantId));
//            processInstanceRecordParamDto.setMainDeptId();
            processInstanceRecordParamDto.setProcessInstanceBizKey(historicProcessInstance.getBusinessKey());
            processInstanceRecordParamDto.setProcessInstanceId(processInstanceId);
            return R.success(processInstanceRecordParamDto);
        }
        return R.fail("流程实例不存在");
    }
}

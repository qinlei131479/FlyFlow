package cc.flyflow.core.service.impl;

import cc.flyflow.common.dto.*;
import cc.flyflow.common.service.core.IProcessInstanceService;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstanceQuery;
import org.flowable.task.api.TaskQuery;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-08 17:30
 */
@Component("processInstanceServiceImplAtCore")
public class ProcessInstanceServiceImpl implements IProcessInstanceService {

    @Resource
    private RuntimeService runtimeService;

    @Resource
    private TaskService taskService;


    @Resource
    private HistoryService historyService;


    /**
     * 删除流程
     *
     * @param processInstanceParamDto
     * @return
     */
    @Transactional
    @Override
    public R delete(ProcessInstanceParamDto processInstanceParamDto) {


        List<String> processInstanceIdList = processInstanceParamDto.getProcessInstanceIdList();
//        for (String processInstanceId : processInstanceIdList) {
//            if (runtimeService.createProcessInstanceQuery().processInstanceTenantId(TenantUtil.get()).processInstanceId(processInstanceId).count() > 0) {
//                runtimeService.deleteProcessInstance(processInstanceId, processInstanceParamDto.getReason());
//            }
//        }

        //批量删除
        if(CollUtil.isNotEmpty(processInstanceIdList)) {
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
                runtimeService.createProcessInstanceQuery().processInstanceTenantId(TenantUtil.get())
                        .processInstanceId(paramDto.getProcessInstanceId())
                        .count();
        if(count>0){

            Map<String, Object> variables = runtimeService.getVariables(paramDto.getProcessInstanceId());


            return R.success(variables);
        }

        List<HistoricVariableInstance> list =
                historyService.createHistoricVariableInstanceQuery().processInstanceId(paramDto.getProcessInstanceId()).list();

        Map<String, Object> variables=new HashMap<>();
        for (HistoricVariableInstance historicVariableInstance : list) {
            variables.put(historicVariableInstance.getVariableName(),historicVariableInstance.getValue());
        }

        return R.success(variables);
    }

    /**
     * 查询进行中的执行变量
     *
     * @param paramDto
     * @return
     */
    @Override
    public R<Map<String, Object>> queryExecutionVariablesOfProcessing(VariableQueryParamDto paramDto) {
        Map<String, Object> variables = runtimeService.getVariables(paramDto.getExecutionId());


        return R.success(variables);
    }

    /**
     * 修改流程变量
     *
     * @param taskParamDto
     * @return
     */
    @Override
    public R editFormValue(TaskParamDto taskParamDto) {
        String processInstanceId = taskParamDto.getProcessInstanceId();
        Map<String, Object> paramMap = taskParamDto.getParamMap();
        if (runtimeService.createProcessInstanceQuery().processInstanceTenantId(TenantUtil.get()).processInstanceId(processInstanceId).count() > 0) {
            runtimeService.setVariables(processInstanceId, paramMap);
        } else {
           return R.fail("流程已结束，不能修改表单");
        }
        return R.success();
    }
}

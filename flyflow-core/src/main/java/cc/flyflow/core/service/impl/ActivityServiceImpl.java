package cc.flyflow.core.service.impl;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.node.ProcessInstanceActivityQueryResultDto;
import cc.flyflow.common.service.core.IActivityService;
import cc.flyflow.common.utils.TenantUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.runtime.ActivityInstance;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.*;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/10/31 21:08
 */
@Component
@Slf4j
public class ActivityServiceImpl implements IActivityService {

    @Resource
    private RuntimeService runtimeService;

    @Resource
    private HistoryService historyService;

    /**
     * 根据流程实例id查询节点信息
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public R<List<ProcessInstanceActivityQueryResultDto>> queryListByProcessInstanceId(String processInstanceId) {

        List<ProcessInstanceActivityQueryResultDto> processInstanceNodeRecordParamDtoList = new ArrayList<>();

        String tenantId = TenantUtil.get();
        //当前历史节点数据
        List<ActivityInstance> activityInstanceList = runtimeService.createActivityInstanceQuery()
                .processInstanceId(processInstanceId)
//                .activityTenantId(tenantId)
                .orderByActivityInstanceStartTime()
                .asc()
                .list();


        //历史节点数据
        List<HistoricActivityInstance> historicActivityInstanceList = historyService.createHistoricActivityInstanceQuery()
                .activityInstanceId(processInstanceId)
//                .activityTenantId(tenantId)
                .orderByHistoricActivityInstanceStartTime().asc().list();

        for (ActivityInstance activityInstance : activityInstanceList) {

            String activityType = activityInstance.getActivityType();
            if (StrUtil.equals(activityType, "sequenceFlow")) {
                continue;
            }

            ProcessInstanceActivityQueryResultDto processInstanceNodeRecordParamDto = new ProcessInstanceActivityQueryResultDto();
            processInstanceNodeRecordParamDto.setFlowId(FlowableUtils.getFlowId(activityInstance.getProcessDefinitionId(), activityInstance.getTenantId()));
            processInstanceNodeRecordParamDto.setProcessInstanceId(activityInstance.getProcessInstanceId());

            processInstanceNodeRecordParamDto.setNodeId(activityInstance.getActivityId());

            processInstanceNodeRecordParamDto.setExecutionId(activityInstance.getExecutionId());
            processInstanceNodeRecordParamDto.setActivityType(activityType);


            Date endTime = activityInstance.getEndTime();

            processInstanceNodeRecordParamDto.setStartDateTime(activityInstance.getStartTime());
            processInstanceNodeRecordParamDto.setEndDateTime(endTime);

            Map<String, Object> paramMap = new HashMap<>();

            if (endTime == null) {
                Map<String, Object> variablesLocal = runtimeService.getVariablesLocal(activityInstance.getExecutionId());
                paramMap.putAll(variablesLocal);

            } else {
                List<HistoricVariableInstance> list = historyService.createHistoricVariableInstanceQuery().processInstanceId(processInstanceId).executionId(activityInstance.getExecutionId())
                        .list();
                for (HistoricVariableInstance historicVariableInstance : list) {
                    paramMap.put(historicVariableInstance.getVariableName(), historicVariableInstance.getValue());
                }
            }

            processInstanceNodeRecordParamDto.setNodeType(MapUtil.getInt(paramMap, FlyFlowConstant.VariableKey.NODE_TYPE));
            processInstanceNodeRecordParamDto.setLocalVariables(paramMap);

            processInstanceNodeRecordParamDtoList.add(processInstanceNodeRecordParamDto);

        }
        for (HistoricActivityInstance activityInstance : historicActivityInstanceList) {
            String activityType = activityInstance.getActivityType();

            ProcessInstanceActivityQueryResultDto processInstanceNodeRecordParamDto = new ProcessInstanceActivityQueryResultDto();
            processInstanceNodeRecordParamDto.setFlowId(FlowableUtils.getFlowId(activityInstance.getProcessDefinitionId(), activityInstance.getTenantId()));
            processInstanceNodeRecordParamDto.setProcessInstanceId(activityInstance.getProcessInstanceId());

            processInstanceNodeRecordParamDto.setNodeId(activityInstance.getActivityId());

            processInstanceNodeRecordParamDto.setExecutionId(activityInstance.getExecutionId());
            processInstanceNodeRecordParamDto.setActivityType(activityType);
            Map<String, Object> paramMap = new HashMap<>();

            {
                List<HistoricVariableInstance> list = historyService.createHistoricVariableInstanceQuery().processInstanceId(processInstanceId).executionId(activityInstance.getExecutionId())
                        .list();
                for (HistoricVariableInstance historicVariableInstance : list) {
                    paramMap.put(historicVariableInstance.getVariableName(), historicVariableInstance.getValue());
                }
            }
            processInstanceNodeRecordParamDto.setNodeType(MapUtil.getInt(paramMap, FlyFlowConstant.VariableKey.NODE_TYPE));

            processInstanceNodeRecordParamDto.setStartDateTime(activityInstance.getStartTime());
            processInstanceNodeRecordParamDto.setEndDateTime(activityInstance.getEndTime());
            processInstanceNodeRecordParamDto.setLocalVariables(paramMap);

            processInstanceNodeRecordParamDtoList.add(processInstanceNodeRecordParamDto);
        }
        return R.success(processInstanceNodeRecordParamDtoList);
    }
}

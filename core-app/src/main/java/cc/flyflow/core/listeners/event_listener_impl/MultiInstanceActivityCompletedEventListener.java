package cc.flyflow.core.listeners.event_listener_impl;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.dto.ProcessInstanceNodeRecordParamDto;
import cc.flyflow.common.dto.flow.FormMappingData;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.node.SubProcessNode;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.core.listeners.EventListenerStrategy;
import cc.flyflow.core.node.NodeDataStoreFactory;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowNode;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.event.impl.FlowableMultiInstanceActivityCompletedEventImpl;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.flowable.engine.impl.persistence.entity.HistoricProcessInstanceEntityImpl;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 多实例节点结束了
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class MultiInstanceActivityCompletedEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        //多实例任务
        FlowableMultiInstanceActivityCompletedEventImpl flowableActivityEvent = (FlowableMultiInstanceActivityCompletedEventImpl) event;
        String activityId = flowableActivityEvent.getActivityId();
        String activityName = flowableActivityEvent.getActivityName();

        log.info("实例完成1 节点id：{} 名字:{}", activityId, activityName);
        DelegateExecution execution = flowableActivityEvent.getExecution();
        String tenantId = execution.getTenantId();

        String executionId = flowableActivityEvent.getExecutionId();
        Map<String, Object> variables = runtimeService.getVariables(executionId);

        String processInstanceId = flowableActivityEvent.getProcessInstanceId();

        String processDefinitionId = flowableActivityEvent.getProcessDefinitionId();
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);

        ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto = new ProcessInstanceNodeRecordParamDto();
        processInstanceNodeRecordParamDto.setFlowId(flowId);
        processInstanceNodeRecordParamDto.setExecutionId(executionId);
        processInstanceNodeRecordParamDto.setProcessInstanceId(processInstanceId);
        processInstanceNodeRecordParamDto.setData(JsonUtil.toJSONString(variables));
        processInstanceNodeRecordParamDto.setNodeId(activityId);
//            processNodeRecordParamDto.setNodeType(nodeDto.getType());
        processInstanceNodeRecordParamDto.setNodeName(activityName);
        processInstanceNodeRecordParamDto.setTenantId(tenantId);
        BizHttpUtil.endNodeEvent(processInstanceNodeRecordParamDto, tenantId);

        StaticLog.info("多实例节点结束了： {} {}  {}", flowId, executionId, activityName);
        Node node = NodeDataStoreFactory.getInstance().getNode(flowId, activityId, tenantId);

        //节点结束通知
        FlowNode flowNode = FlowableUtils.getFlowNode(execution.getProcessInstanceId(), activityId);
        String isEndNode = FlowableUtils.getValueFromExtension(flowNode, FlyFlowConstant.VariableKey.IS_NODE_END_KEY);
        log.info("多实例节点：{} {} 是否是结束节点：{}", activityId, activityName, isEndNode);

        //判断下 如果是子流程  处理多实例子流程 子主参数传递
        if (node.getType() == NodeTypeEnum.SUB_PROCESS.getValue()) {
            SubProcessNode subProcessNode = (SubProcessNode) node;
            if (subProcessNode.getMultiple()) {
                //处理多实例下参数传递
                List<FormMappingData> cpFormList = subProcessNode.getCpFormList();
                if (CollUtil.isNotEmpty(cpFormList) && StrUtil.isNotBlank(subProcessNode.getMultiCpFormMainFormId())) {


                    List<? extends DelegateExecution> executions = execution.getExecutions();

                    //查询所有的该节点的子流程id
                    List<String> subProcessInstanceId = BizHttpUtil.querySubProcessInstanceIdByExecutionId(executionId, execution.getTenantId());
                    if (CollUtil.isNotEmpty(subProcessInstanceId)) {


                        HistoryService historyService = SpringUtil.getBean(HistoryService.class);

                        List<HistoricProcessInstance> historicProcessInstanceList = historyService.createHistoricProcessInstanceQuery()
                                .superProcessInstanceId(processInstanceId)
                                .processInstanceIds(new HashSet<>(subProcessInstanceId))

                                .list();


                        List<String> relatedProcessInstanceIdList = new ArrayList<>();
                        for (HistoricProcessInstance historicProcessInstance : historicProcessInstanceList) {
                            HistoricProcessInstanceEntityImpl historicProcessInstanceEntity = (HistoricProcessInstanceEntityImpl) historicProcessInstance;

                            //相等说明是当前最后一个子流程实例
                            if (StrUtil.equals(historicProcessInstanceEntity.getEndActivityId(), activityId)) {
                                continue;
                            }

                            relatedProcessInstanceIdList.add(historicProcessInstanceEntity.getProcessInstanceId());


                        }

                        List<Map<String, Object>> paramList = new ArrayList<>();

                        //这里处理的是流程已经结束的历史子流程实例
                        for (String s : relatedProcessInstanceIdList) {

                            List<HistoricVariableInstance> list =
                                    historyService.createHistoricVariableInstanceQuery().processInstanceId(s).list();

                            Map<String, Object> processVariables =
                                    list.stream().collect(Collectors.toMap(HistoricVariableInstance::getVariableName, HistoricVariableInstance::getValue));


                            Map<String, Object> map = new HashMap<>();
                            for (FormMappingData formMappingData : cpFormList) {
                                Object o = processVariables.get(formMappingData.getField());
                                map.put(formMappingData.getValue(), o);
                            }
                            paramList.add(map);

                        }

                        //此处处理的是刚结束的子流程实例
                        for (DelegateExecution delegateExecution : executions) {

                            ExecutionEntityImpl executionEntity = (ExecutionEntityImpl) delegateExecution;
                            ExecutionEntityImpl subProcessInstance = executionEntity.getSubProcessInstance();
                            if (subProcessInstance != null) {
                                //这说明是最后一个子流程实例 事务还未提交  获取其变量存储
                                Map<String, Object> processVariables = subProcessInstance.getVariables();

                                Map<String, Object> map = new HashMap<>();

                                for (FormMappingData formMappingData : cpFormList) {
                                    Object o = processVariables.get(formMappingData.getField());
                                    map.put(formMappingData.getValue(), o);
                                }
                                paramList.add(map);
                            }
                        }

                        execution.setVariable(subProcessNode.getMultiCpFormMainFormId(), paramList);
                    }
                }
            }
        }


    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.MULTI_INSTANCE_ACTIVITY_COMPLETED_WITH_CONDITION.toString());
        afterPropertiesSet(FlowableEngineEventType.MULTI_INSTANCE_ACTIVITY_COMPLETED.toString());

    }
}

package cc.flyflow.core.listeners.event_listener_impl;

import cc.flyflow.common.dto.node.ProcessInstanceSequenceRecordDto;
import cc.flyflow.core.listeners.EventListenerStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.event.impl.FlowableSequenceFlowTakenEventImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * 分支执行
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class SequenceFlowTakenEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {

        org.flowable.engine.delegate.event.impl.FlowableSequenceFlowTakenEventImpl e = (FlowableSequenceFlowTakenEventImpl) event;

        DelegateExecution execution = e.getExecution();

        String tenantId = execution.getTenantId();
        String executionId = e.getExecutionId();
        String activityId = e.getId();
        String processInstanceId = e.getProcessInstanceId();
        String processDefinitionId = e.getProcessDefinitionId();
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);


        Integer sequenceFlowIndexFromExtension = FlowableUtils.getSequenceFlowIndexFromExtension(e.getExecution().getCurrentFlowElement());
        log.info("获取分支执行顺序：{}",sequenceFlowIndexFromExtension);

        String nodeName =StrUtil.format("{}->{}",e.getSourceActivityName(),e.getTargetActivityName());


        {
            ProcessInstanceSequenceRecordDto processInstanceNodeRecordParamDto = new ProcessInstanceSequenceRecordDto();

            processInstanceNodeRecordParamDto.setSourceNodeId(e.getSourceActivityId());
            processInstanceNodeRecordParamDto.setTargetNodeId(e.getTargetActivityId());
            processInstanceNodeRecordParamDto.setBranchIndex(sequenceFlowIndexFromExtension);



            processInstanceNodeRecordParamDto.setFlowId(flowId);
            processInstanceNodeRecordParamDto.setProcessInstanceId(processInstanceId);
            processInstanceNodeRecordParamDto.setNodeId(activityId);
            processInstanceNodeRecordParamDto.setFlowUniqueId(FlowableUtils.getFlowUniqueId(activityId,flowId,
                    processInstanceId, tenantId));


            processInstanceNodeRecordParamDto.setNodeName(nodeName);
            processInstanceNodeRecordParamDto.setExecutionId(executionId);
            BizHttpUtil.executSequenceEvent(processInstanceNodeRecordParamDto, tenantId);
        }

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.SEQUENCEFLOW_TAKEN.toString());

    }
}

package cc.flyflow.core.listeners.event_listener_impl;

import cc.flyflow.common.constants.NodeTypeEnum;
import cc.flyflow.common.dto.ProcessInstanceNodeRecordParamDto;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.core.listeners.EventListenerStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.event.impl.FlowableSequenceFlowTakenEventImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.Map;

import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.NODE_JUMP_KEY;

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
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

//        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, activityId, tenantId);
//        if (node == null) {
//            return;
//        }


        Integer sequenceFlowIndexFromExtension = FlowableUtils.getSequenceFlowIndexFromExtension(e.getExecution().getCurrentFlowElement());
        log.info("获取分支执行顺序：{}",sequenceFlowIndexFromExtension);

        String nodeName =StrUtil.format("{}->{}",e.getSourceActivityName(),e.getTargetActivityName());
        Integer type = NodeTypeEnum.SEQUENCE_FLOW.getValue();

        Map<String, Object> processVariables = runtimeService.getVariables(executionId);

        {
            ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto = new ProcessInstanceNodeRecordParamDto();
            processInstanceNodeRecordParamDto.setFlowId(flowId);
            processInstanceNodeRecordParamDto.setProcessInstanceId(processInstanceId);
//            processNodeRecordParamDto.setChildExecutionId(childExecutionIdList);
            processInstanceNodeRecordParamDto.setData(JsonUtil.toJSONString(processVariables));
            processInstanceNodeRecordParamDto.setNodeId(activityId);
//        processInstanceNodeRecordParamDto.setFromNodeId();
            processInstanceNodeRecordParamDto.setParentNodeId(MapUtil.getStr(processVariables, StrUtil.format(NODE_JUMP_KEY, activityId)));
            processInstanceNodeRecordParamDto.setFlowUniqueId(FlowableUtils.getFlowUniqueId(activityId,flowId,
                    processInstanceId, tenantId));


            processInstanceNodeRecordParamDto.setNodeType(type);

            processInstanceNodeRecordParamDto.setNodeName(nodeName);
            processInstanceNodeRecordParamDto.setExecutionId(executionId);
            processInstanceNodeRecordParamDto.setTenantId(tenantId);
            BizHttpUtil.startNodeEvent(processInstanceNodeRecordParamDto, tenantId);
        }
        {


            //通知节点结束了

            saveNodeEndEventContent(flowId,processInstanceId,activityId,nodeName,executionId,tenantId,
                    processVariables);
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.SEQUENCEFLOW_TAKEN.toString());

    }
}

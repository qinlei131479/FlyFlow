package cc.flyflow.core.listeners.event_listener_impl;

import cc.flyflow.core.listeners.EventListenerStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.ProcessInstanceNodeRecordParamDto;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * 多实例节点结束了
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class MultiInstanceActivityCancelledEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {
        org.flowable.engine.delegate.event.impl.FlowableMultiInstanceActivityCancelledEventImpl e = (org.flowable.engine.delegate.event.impl.FlowableMultiInstanceActivityCancelledEventImpl) event;

        String activityId = e.getActivityId();
        String processInstanceId = e.getProcessInstanceId();
        String executionId = e.getExecutionId();

        DelegateExecution execution = e.getExecution();
        String tenantId = execution.getTenantId();

        //节点唯一id
        Object nodeUniqueIdObj = execution.getVariable(FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);
        Assert.isFalse(StrUtil.isBlankIfStr(nodeUniqueIdObj));

        ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto = new ProcessInstanceNodeRecordParamDto();

        processInstanceNodeRecordParamDto.setProcessInstanceId(processInstanceId);


        processInstanceNodeRecordParamDto.setExecutionId(executionId);
        processInstanceNodeRecordParamDto.setNodeId(activityId);
        processInstanceNodeRecordParamDto.setNodeName(e.getActivityName());

        processInstanceNodeRecordParamDto.setTenantId(execution.getTenantId());
        processInstanceNodeRecordParamDto.setNodeUniqueId(Convert.toStr(nodeUniqueIdObj));

        BizHttpUtil.cancelNodeEvent(processInstanceNodeRecordParamDto, tenantId);

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.MULTI_INSTANCE_ACTIVITY_CANCELLED.toString());

    }
}

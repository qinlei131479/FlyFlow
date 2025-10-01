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
 * 节点取消了
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class ActivityCanceledEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {
        //任务取消了
        org.flowable.engine.delegate.event.impl.FlowableActivityCancelledEventImpl activityCancelledEvent = (org.flowable.engine.delegate.event.impl.FlowableActivityCancelledEventImpl) event;
        String activityId = activityCancelledEvent.getActivityId();
        String activityName = activityCancelledEvent.getActivityName();

        String executionId = activityCancelledEvent.getExecutionId();
        String processInstanceId = activityCancelledEvent.getProcessInstanceId();

        log.info("取消的节点：{}   {} {}  {}", activityId, activityName, processInstanceId, executionId);
        DelegateExecution execution = activityCancelledEvent.getExecution();


        {
            //节点唯一id
            Object nodeUniqueIdObj = execution.getVariable(FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);
            Assert.isFalse(StrUtil.isBlankIfStr(nodeUniqueIdObj));


            //节点取消了
            ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto = new ProcessInstanceNodeRecordParamDto();

            processInstanceNodeRecordParamDto.setProcessInstanceId(processInstanceId);


            processInstanceNodeRecordParamDto.setExecutionId(executionId);
            processInstanceNodeRecordParamDto.setNodeId(activityId);
            processInstanceNodeRecordParamDto.setNodeName(activityName);
            processInstanceNodeRecordParamDto.setNodeUniqueId(Convert.toStr(nodeUniqueIdObj));

            processInstanceNodeRecordParamDto.setTenantId(execution.getTenantId());
            BizHttpUtil.cancelNodeEvent(processInstanceNodeRecordParamDto, execution.getTenantId());
        }

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.ACTIVITY_CANCELLED.toString());

    }
}

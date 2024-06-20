package cc.flyflow.core.listeners.event_listener_impl;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.StatusEnum;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.node.ClaimNode;
import cc.flyflow.common.dto.third.UserDto;
import cc.flyflow.common.utils.FlowUtil;
import cc.flyflow.core.listeners.EventListenerStrategy;
import cc.flyflow.core.node.AssignUserStrategyFactory;
import cc.flyflow.core.node.ParamDataStoreFactory;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEngineEventType;
import org.flowable.common.engine.api.delegate.event.FlowableEntityEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 任务创建了
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-10-10 10:12
 */
@Slf4j
@Component
public class TaskCreatedEventListener implements EventListenerStrategy, InitializingBean {
    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    @Override
    public void handle(FlowableEvent event) {

        TaskService taskService = SpringUtil.getBean(TaskService.class);
        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);


        //任务完成
        FlowableEntityEvent flowableEntityEvent = (FlowableEntityEvent) event;
        TaskEntityImpl task = (TaskEntityImpl) flowableEntityEvent.getEntity();
        String executionId = task.getExecutionId();

        //nodeid
        String nodeId = task.getTaskDefinitionKey();

        //实例id
        String processInstanceId = task.getProcessInstanceId();

        String processDefinitionId = task.getProcessDefinitionId();
        //流程id
        String tenantId = task.getTenantId();
        String flowId = FlowableUtils.getFlowId(processDefinitionId, tenantId);


        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);
        if(node!=null){
            taskService.setVariableLocal(task.getId(), FlyFlowConstant.VariableKey.NODE_TYPE, node.getType());
        }

        //发起人
        String rootUserId = FlowUtil.getStartUserId(task.getVariables());

        if (node instanceof ClaimNode) {
            //监听器
            ClaimNode claimNode = (ClaimNode) node;
            Map<String, Object> variables = task.getVariables();

            Integer assignedType = claimNode.getAssignedType();

            List<String> userIdTempList = AssignUserStrategyFactory.getStrategy(assignedType).getUserIdList(node, rootUserId,
                    variables, tenantId,assignedType ,processInstanceId );
            List<String> userIdList = new ArrayList<>();

            if (CollUtil.isNotEmpty(userIdTempList)) {
                //删除掉被禁用的
                Map<String, UserDto> userDtoMap = BizHttpUtil.batchQueryUserList(userIdTempList, tenantId).getData();
                for (String s : userIdTempList) {
                    UserDto userDto = userDtoMap.get(s);
                    if (userDto == null || userDto.getStatus() != StatusEnum.ENABLE.getValue()) {
                        continue;
                    }
                    userIdList.add(s);
                }
            }


            for (String s : userIdList) {
                taskService.addCandidateUser(task.getId(), s);
            }
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlowableEngineEventType.TASK_CREATED.toString());

    }
}

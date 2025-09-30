package cc.flyflow.core.listeners;

import cc.flyflow.core.utils.FlowableUtils;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.TaskService;
import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;

import java.util.List;

/**
 * 审批节点
 */
@Slf4j
public class CrossTenantApprovalCreateListener implements TaskListener {
    @Override
    public void notify(DelegateTask delegateTask) {

        TaskService taskService = SpringUtil.getBean(TaskService.class);


        String assignee = delegateTask.getAssignee();
        String name = delegateTask.getName();
        log.info("跨租户审批人创建了 任务{}-执行人:{}", name, assignee);
        String processInstanceId = delegateTask.getProcessInstanceId();
        TaskEntityImpl taskEntity = (TaskEntityImpl) delegateTask;
        String taskId = taskEntity.getId();

        List<String> split = StrUtil.split(assignee, FlyFlowConstant.CROSS_ASSIGNEE_SPLIT_SYMBOL);

        String processTenantId = taskEntity.getTenantId();

        if (split.size() > 1) {
            //如果跨租户审批人不存在 那会找到主流程的审批人替换 所以就没有跨租户的分隔了
            //处理跨租户的租户id和执行人id
            taskEntity.setTenantId(split.get(0));
            //设置执行人--这样设置 可以将历史人物的审批人改了
            taskService.setAssignee(taskId, split.get(1));
        }


        String nodeId = taskEntity.getTaskDefinitionKey();
        String processDefinitionId = taskEntity.getProcessDefinitionId();
        //流程id
        String flowId = FlowableUtils.getFlowId(processDefinitionId, processTenantId);

        //设置流程唯一id
//        taskService.setVariableLocal(taskId, FlyFlowConstant.VariableKey.FLOW_UNIQUE_ID,
//                FlowableUtils.getFlowUniqueId(nodeId, flowId, processInstanceId, processTenantId)
//        );
        //设置流程租户id
        taskService.setVariableLocal(taskId, FlyFlowConstant.VariableKey.PROCESS_TENANT_ID,
                processTenantId
        );


    }
}

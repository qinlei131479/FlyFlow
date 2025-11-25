package cc.flyflow.plugins.flowable.listeners;

import lombok.extern.slf4j.Slf4j;
import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;

/**
 * 经办节点
 */
@Slf4j
public class VoteCreateListener implements TaskListener {
    @Override
    public void notify(DelegateTask delegateTask) {



        String assignee = delegateTask.getAssignee();
        String name = delegateTask.getName();
        log.info("审批人创建了 任务{}-执行人:{}", name, assignee);





    }
}

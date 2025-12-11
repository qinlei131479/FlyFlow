package cc.flyflow.plugins.flowable.servicetask;

import cc.flyflow.plugins.flowable.servicetask.ext.ManualServiceTask;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;

/**
 * 发起人任务处理器--java服务任务
 *
 * @author: xiaoge
 */
@Slf4j
public class StartNodeServiceTask extends ManualServiceTask {


    /**
     * 执行 业务
     *
     * @param execution  执行对象
     * @param mainNodeId  业务节点id
     * @param activityId 当前节点id
     */
    @Override
    public void executeTask(DelegateExecution execution, String mainNodeId, String activityId) {



    }

    /**
     * 是否运行跳回
     *
     * @param execution  执行对象
     * @param mainNodeId  业务节点id
     * @param activityId 当前节点id
     */
    @Override
    public boolean allowJumBack(DelegateExecution execution, String mainNodeId, String activityId) {

        return true;
    }
}

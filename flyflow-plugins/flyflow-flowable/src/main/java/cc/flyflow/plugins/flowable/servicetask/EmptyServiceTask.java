package cc.flyflow.plugins.flowable.servicetask;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * 空任务处理器--java服务任务
 */
@Slf4j
public class EmptyServiceTask implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {

        log.info("空任务--{}:{}", execution.getId(), execution.getEventName());

    }
}

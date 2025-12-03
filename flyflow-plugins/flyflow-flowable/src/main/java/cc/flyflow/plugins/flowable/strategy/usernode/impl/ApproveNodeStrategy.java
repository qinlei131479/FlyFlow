package cc.flyflow.plugins.flowable.strategy.usernode.impl;

import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.plugins.flowable.strategy.usernode.NodeStrategy;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("coreApproveNodeStrategy")
@Slf4j
public class ApproveNodeStrategy implements NodeStrategy, InitializingBean {

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.APPROVAL.getValue());
    }

    /**
     * 返回执行人id列表
     *
     * @param execution
     * @param uIdex
     * @return
     */
    @Override
    public List<String> resolveAssignee(DelegateExecution execution, Integer uIdex) {
        return resolveCommonAssignee(execution);
    }




}

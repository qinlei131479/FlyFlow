package cc.flyflow.plugins.flowable.strategy.usernode.impl;

import cc.flyflow.plugins.flowable.strategy.usernode.NodeStrategy;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("coreVoteNodeStrategy")
@Slf4j
public class VoteNodeStrategy implements NodeStrategy, InitializingBean {


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.VOTE.getValue());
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

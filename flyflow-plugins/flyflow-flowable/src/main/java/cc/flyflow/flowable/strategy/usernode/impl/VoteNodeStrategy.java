package cc.flyflow.flowable.strategy.usernode.impl;

import cc.flyflow.flowable.strategy.usernode.NodeStrategy;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.VoteNode;
import cc.flyflow.inner.api.dto.node.config.Nobody;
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
     * @return
     */
    @Override
    public List<String> resolveAssignee(DelegateExecution execution) {
        return resolveCommonAssignee(execution);
    }


    /**
     * 查询处理人为空的配置
     *
     * @param node 节点
     * @return
     */
    @Override
    public Nobody getNobody(Node node) {
        VoteNode voteNode = (VoteNode) node;
        return voteNode.getNobody();
    }


}

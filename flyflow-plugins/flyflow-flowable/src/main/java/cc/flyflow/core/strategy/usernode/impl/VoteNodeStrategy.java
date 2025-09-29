package cc.flyflow.core.strategy.usernode.impl;

import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.dto.flow.node.config.Nobody;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.VoteNode;
import cc.flyflow.core.strategy.usernode.NodeStrategy;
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

package cc.flyflow.flowable.strategy.usernode.impl;

import cc.flyflow.flowable.strategy.usernode.NodeStrategy;
import cc.flyflow.flowable.utils.FlowableUtils;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Nobody;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component("coreRootNodeStrategy")
@Slf4j
public class RootNodeStrategy implements NodeStrategy, InitializingBean {


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.ROOT.getValue());
    }

    /**
     * 返回执行人id列表
     *
     * @param execution
     * @return
     */
    @Override
    public List<String> resolveAssignee(DelegateExecution execution) {

        List<String> assignList = new ArrayList<>();

        String startUserId = FlowableUtils.getStartUserId(execution);


        assignList.add(startUserId);

        return assignList;
    }


    /**
     * 查询处理人为空的配置
     *
     * @param node 节点
     * @return
     */
    @Override
    public Nobody getNobody(Node node) {

        return null;
    }


}

package cc.flyflow.plugins.flowable.strategy.usernode.impl;

import cc.flyflow.plugins.flowable.strategy.usernode.NodeStrategy;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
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
     * @param uIdex
     * @return
     */
    @Override
    public List<String> resolveAssignee(DelegateExecution execution, Integer uIdex) {

        List<String> assignList = new ArrayList<>();

        String startUserId = FlowableUtils.getStartUserId(execution);


        assignList.add(startUserId);

        return assignList;
    }




}

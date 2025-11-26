package cc.flyflow.plugins.flowable.strategy.usernode.impl;

import cc.flyflow.outer.api.constants.NodeTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component("coreCrossTenantApproveNodeStrategy")
@Slf4j
public class CrossTenantApproveNodeStrategy extends ApproveNodeStrategy {

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.CROSS_TENANT_APPROVAL.getValue());
    }


}

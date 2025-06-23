package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.service.IProcessInstanceRecordService;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.CrossTenantApproveNode;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cc.flyflow.common.constants.FlyFlowConstant.CROSS_ASSIGNEE_SPLIT_SYMBOL;

/**
 * @author zhj
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class OuterTenantStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {

    private final IProcessInstanceRecordService processInstanceRecordService;


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.OUTER_TENANT);
    }

    /**
     * 处理评论显示
     *
     * @param node
     * @param processInstanceId
     * @param paramMap
     * @param flowId
     * @param tenantId
     * @param processTenantId
     */
    @Override
    public List<NodeUser> handle(Node node, String processInstanceId,
                                 Map<String, Object> paramMap, String flowId, String tenantId, String processTenantId) {

        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();

        CrossTenantApproveNode crossTenantApproveNode= (CrossTenantApproveNode) node;

        String targetTenantId = crossTenantApproveNode.getTargetTenantId();
        NodeUser nodeUser =
                NodeUser.builder().id(StrUtil.format("{}{}{}",targetTenantId,CROSS_ASSIGNEE_SPLIT_SYMBOL,"294308825536339968")).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
        dataList.add(nodeUser);
        return dataList;
    }
}

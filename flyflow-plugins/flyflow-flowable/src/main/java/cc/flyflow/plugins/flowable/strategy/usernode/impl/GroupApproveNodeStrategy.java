package cc.flyflow.plugins.flowable.strategy.usernode.impl;

import cc.flyflow.inner.api.dto.node.GroupApproveNode;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.strategy.usernode.NodeStrategy;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cn.hutool.core.lang.Assert;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.List;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.ASSIGNEE_LIST;

@Component("coreGroupApproveNodeStrategy")
@Slf4j
public class GroupApproveNodeStrategy implements NodeStrategy, InitializingBean {

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(NodeTypeEnum.GROUP_APPROVAL.getValue());
    }

    /**
     * 返回执行人id列表
     *
     * @param execution
     * @param index
     * @return
     */
    @Override
    public List<String> resolveAssignee(DelegateExecution execution, Integer index) {


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);



        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String tenantId = execution.getTenantId();


        String flowId = entity.getProcessDefinitionKey();

        String mainNodeId = FlowableUtils.getNodeIdFromExtension(entity.getProcessInstanceId(), entity.getActivityId());

        ExecutionEntityImpl parent = entity.getParent();

        if (parent.isMultiInstanceRoot()) {

            Object assignee = runtimeService.getVariableLocal(parent.getId(), ASSIGNEE_LIST);


            if (assignee != null) {
                return (List<String>) assignee;
            }
        }




        //节点数据
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, mainNodeId, tenantId);

        Assert.notNull(node, "节点不能为空");
        GroupApproveNode groupApproveNode = (GroupApproveNode) node;
        SuperUserNode superUserNode = groupApproveNode.getGroupUserList().get(index);
        superUserNode.setId(mainNodeId);
        superUserNode.setNodeName(node.getNodeName());
        superUserNode.setType(node.getType());
        return handleUserIdList(execution, superUserNode, entity.getActivityId());

    }



}

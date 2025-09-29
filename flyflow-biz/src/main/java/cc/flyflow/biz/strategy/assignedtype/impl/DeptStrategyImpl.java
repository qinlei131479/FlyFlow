package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.inner.api.strategy.ApiStrategyFactory;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.DeptDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author zhj
 */
@Component
@Slf4j
public class DeptStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {


    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.FIXED_DEPT);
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

        SuperUserNode superUserNode = (SuperUserNode) node;

        //表单部门

        List<NodeUser> nodeUserList = superUserNode.getNodeUserList();
        List<String> deptIdList = nodeUserList.stream().map(NodeUser::getId).collect(Collectors.toList());

        Set<String> deptIdSet = new LinkedHashSet<>(deptIdList);


        //需要查询下级部门的id集合
        List<String> queryChildrenDeptIdList =
                nodeUserList.stream().filter(w -> w.getType().equals(NodeUserTypeEnum.DEPT.getValue()) && w.getContainChildrenDept()).map(NodeUser::getId).collect(Collectors.toList());

        List<DeptDto> deptList = ApiStrategyFactory.getStrategy().batchLoadChildDept(queryChildrenDeptIdList);

        deptIdSet.addAll(deptList.stream().map(DeptDto::getId).collect(Collectors.toSet()));


        deptIdList.clear();
        deptIdList.addAll(deptIdSet);


        return handleDeptInfo(deptIdList, superUserNode, processTenantId);


    }
}

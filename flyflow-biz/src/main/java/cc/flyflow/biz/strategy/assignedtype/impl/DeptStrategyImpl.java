package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.api.ApiStrategyFactory;
import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.common.utils.TenantUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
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

    @Resource
    private IRemoteService remoteService;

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
        return TenantUtil.setAndReverse(processTenantId,()->{
            SuperUserNode superUserNode= (SuperUserNode) node;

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


            return handleDeptInfo(deptIdList,superUserNode, processTenantId);
        });


    }
}

package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.vo.node.NodeShowVo;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.service.biz.IRemoteService;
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
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.FIXED_DEPT);
    }

    /**
     * 处理评论显示
     *
     * @param node
     * @param processInstanceId
     * @param nodeVo
     * @param paramMap
     */
    @Override
    public List<NodeUser> handle(Node node, String processInstanceId, NodeShowVo nodeVo,
                                 Map<String, Object> paramMap) {

        SuperUserNode superUserNode= (SuperUserNode) node;

        //表单部门

        List<NodeUser> nodeUserList = superUserNode.getNodeUserList();
        List<String> deptIdList = nodeUserList.stream().map(NodeUser::getId).collect(Collectors.toList());

        Set<String> deptIdSet = new LinkedHashSet<>(deptIdList);


        //需要查询下级部门的id集合
        List<String> queryChildrenDeptIdList =
                nodeUserList.stream().filter(w -> w.getType().equals(NodeUserTypeEnum.DEPT.getKey()) && w.getContainChildrenDept()).map(NodeUser::getId).collect(Collectors.toList());
        Map<String, List<DeptDto>> childrenDeptMap =
                remoteService.batchQueryChildDeptList(queryChildrenDeptIdList).getData();
        for (Map.Entry<String, List<DeptDto>> entry : childrenDeptMap.entrySet()) {
            Set<String> collect = entry.getValue().stream().map(DeptDto::getId).collect(Collectors.toSet());
            deptIdSet.addAll(collect);
        }



        deptIdList.clear();
        deptIdList.addAll(deptIdSet);

        String deptUserType = superUserNode.getDeptUserType();

       return handleDeptInfo(deptUserType,deptIdList,superUserNode.getRoleList(),superUserNode.getPostList());

    }
}

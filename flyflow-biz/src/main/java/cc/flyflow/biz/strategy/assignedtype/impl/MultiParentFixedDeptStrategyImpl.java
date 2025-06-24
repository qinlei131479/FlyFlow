package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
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
public class MultiParentFixedDeptStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {

    @Resource
    private IRemoteService remoteService;

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.FIXED_MULTI_PARENT_DEPT);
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
        return TenantUtil.setAndReverse(processTenantId,()-> {

            SuperUserNode superUserNode= (SuperUserNode) node;

            //表单部门

            List<NodeUser> nodeUserList = superUserNode.getNodeUserList();
            List<String> deptIdList = nodeUserList.stream().map(NodeUser::getId).collect(Collectors.toList());

            //发起人的部门
            String deptId = MapUtil.getStr(paramMap,
                    FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);

            Set<String> list=new LinkedHashSet<>();
            for (String s : deptIdList) {
                List<DeptDto> data = remoteService.queryParentDeptListAtUntilFixDeptId(deptId, s).getData();
                list.addAll(data.stream().map(DeptDto::getId).collect(Collectors.toList()));
            }


            return handleDeptInfo( CollUtil.newArrayList(list),
                    superUserNode, processTenantId);
        });

    }
}

package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.inner.api.api.biz.BizApi;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.dto.third.DeptDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import jakarta.annotation.Resource;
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
public class MultiParentFixedDeptStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {

    @Resource
    private BizApi bizApi;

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

        SuperUserNode superUserNode = (SuperUserNode) node;

        //表单部门

        List<NodeUser> nodeUserList = superUserNode.getNodeUserList();
        List<String> deptIdList = nodeUserList.stream().map(NodeUser::getId).collect(Collectors.toList());

        //发起人的部门
        String deptId = MapUtil.getStr(paramMap,
                FlyFlowConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);

        Set<String> list = new LinkedHashSet<>();
        for (String s : deptIdList) {
            List<DeptDto> data = bizApi.queryParentDeptListAtUntilFixDeptId(deptId, s).getData();
            list.addAll(data.stream().map(DeptDto::getId).collect(Collectors.toList()));
        }


        return handleDeptInfo(CollUtil.newArrayList(list),
                superUserNode, processTenantId);

    }
}

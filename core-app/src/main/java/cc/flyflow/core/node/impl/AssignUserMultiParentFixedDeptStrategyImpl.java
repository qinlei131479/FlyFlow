package cc.flyflow.core.node.impl;

import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.core.node.AssignUserStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 来自指定部门
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-07-31 11:30
 */
@Component
public class AssignUserMultiParentFixedDeptStrategyImpl implements InitializingBean, AssignUserStrategy {
    @Override
    public List<String> handle(Node node, String rootUserId, Map<String, Object> variables, String tenantId) {
        SuperUserNode superUserNode= (SuperUserNode) node;


        Set<String> assignList = new HashSet<>();
        //表单值


        String deptUserType = superUserNode.getDeptUserType();

        //是否包含子级部门

        String deptId = MapUtil.getStr(variables,
                ProcessInstanceConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);
        {


            List<NodeUser> nodeUserDtoList = superUserNode.getNodeUserList();

            List<String> deptIdList = nodeUserDtoList.stream().map(w -> String.valueOf(w.getId())).collect(Collectors.toList());
            Set<String> deptIdSet = new LinkedHashSet<>();

            for (String s : deptIdList) {
                List<DeptDto> data = BizHttpUtil.queryParentDeptListAtUntilFixDeptId(deptId,tenantId, s).getData();
                deptIdSet.addAll(data.stream().map(DeptDto::getId).collect(Collectors.toList()));
            }



            if (CollUtil.isNotEmpty(deptIdSet)) {


                Set<String> strings = handleDeptInfo(tenantId, deptUserType, CollUtil.newArrayList(deptIdSet),
                        superUserNode.getRoleList(),
                        superUserNode.getPostList());
                assignList.addAll(strings);


            }

        }
        return new ArrayList<>(assignList);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.FIXED_MULTI_PARENT_DEPT);

    }
}

package cc.flyflow.core.node.impl;

import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.R;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.DeptDto;
import cc.flyflow.core.node.AssignUserStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 连续多级部门
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-07-07 13:42
 */
@Component
public class AssignUserStaterDeptMultiLevelDeptStrategyImpl implements InitializingBean, AssignUserStrategy {
    @Override
    public List<String> handle(Node node, String rootUserId, Map<String, Object> variables, String tenantId) {

        SuperUserNode superUserNode = (SuperUserNode) node;

        List<String> userIdList = new ArrayList<>();
        //第几级主管审批截止
        Integer level = superUserNode.getDeptLeaderLevel();


        //去获取主管

        Boolean querySortAsc = superUserNode.getQuerySortAsc();
        List<DeptDto> deptDtoList = null;
        String deptId = MapUtil.getStr(variables,
                ProcessInstanceConstant.VariableKey.START_USER_MAIN_DEPTID_KEY);
        if (querySortAsc) {

            R<List<DeptDto>> r =
                    BizHttpUtil.queryParentDeptListAtUntilLevel(deptId,
                            tenantId, level);

            deptDtoList = r.getData();

        } else {
            R<List<DeptDto>> r =
                    BizHttpUtil.queryChildDeptListAtUntilLevel(deptId,tenantId, level);

            deptDtoList = r.getData();
        }

        //上级主管依次审批


        if (CollUtil.isNotEmpty(deptDtoList)) {
            List<String> deptIdList = deptDtoList.stream().map(DeptDto::getId).collect(Collectors.toList());

            Set<String> strings = handleDeptInfo(tenantId, superUserNode.getDeptUserType(), deptIdList, superUserNode.getRoleList(),
                    superUserNode.getPostList());
            userIdList.addAll(strings);
        }


        return userIdList;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.STARTER_DEPT_MULTI_LEVEL_DEPT);

    }
}

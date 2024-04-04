package cc.flyflow.core.node.impl;

import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.core.node.AssignUserStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.third.DeptDto;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 指定部门主管
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-07-07 13:42
 */
@Component
public class AssignUserFixedDeptLeaderStrategyImpl implements InitializingBean, AssignUserStrategy {
    @Override
    public List<String> handle(Node node, String rootUserId, Map<String, Object> variables, String tenantId) {

        SuperUserNode superUserNode= (SuperUserNode) node;

        Set<String> userIdList = new HashSet<>();


        List<NodeUser> userDtoList = superUserNode.getNodeUserList();
        //部门id
        List<String> deptIdList = userDtoList.stream()
                .filter(w -> StrUtil.equals(w.getType(), NodeUserTypeEnum.DEPT.getKey()))
                .map(w -> Convert.toStr(w.getId())).collect(Collectors.toList());

        //去获取主管


        if (CollUtil.isNotEmpty(deptIdList)) {

            List<DeptDto> deptDtoList = BizHttpUtil.queryDeptList(deptIdList, tenantId);
            for (DeptDto deptDto : deptDtoList) {
                List<String> leaderUserIdList = deptDto.getLeaderUserIdList();

                if (CollUtil.isNotEmpty(leaderUserIdList)) {
                    userIdList.addAll(leaderUserIdList);
                }
            }

        }

        return new ArrayList<>(userIdList);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.FIXED_DEPT_LEADER);

    }
}

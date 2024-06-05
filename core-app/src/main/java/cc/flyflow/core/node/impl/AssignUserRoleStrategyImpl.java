package cc.flyflow.core.node.impl;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.dto.third.UserPropertyDto;
import cc.flyflow.core.node.AssignUserStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 来自角色
 * @author Huijun Zhao
 * @description
 * @date 2023-07-07 13:42
 */
@Component
public class AssignUserRoleStrategyImpl implements InitializingBean, AssignUserStrategy {
    @Override
    public List<String> handle(Node node, String rootUserId, Map<String, Object> variables, String tenantId) {

        SuperUserNode superUserNode= (SuperUserNode) node;

        List<String> assignList=new ArrayList<>();

        //角色

        List<NodeUser> nodeUserList = superUserNode.getNodeUserList();

        List<String> roleIdList = nodeUserList.stream().map(NodeUser::getId).collect(Collectors.toList());


        List<UserPropertyDto> userPropertyDtoList = BizHttpUtil.queryUserPropertyListByRoleIdList(roleIdList, tenantId).getData();
        for (String roleId : roleIdList) {
            List<UserPropertyDto> dtoList = userPropertyDtoList.stream().filter(w -> StrUtil.equals(w.getRoleId(), roleId)).collect(Collectors.toList());
            for (UserPropertyDto userPropertyDto : dtoList) {
                String userId = userPropertyDto.getUserId();
                if(assignList.contains(userId)){
                    continue;
                }
                assignList.add(userId);
            }
        }

        return assignList;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.ROLE);

    }
}

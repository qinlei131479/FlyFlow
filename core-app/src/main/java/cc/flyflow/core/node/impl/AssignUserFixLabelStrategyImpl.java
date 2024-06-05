package cc.flyflow.core.node.impl;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.flow.Node;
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
 * 指定具体用户
 *
 * @author Huijun Zhao
 * @description
 * @date 2023-07-07 13:42
 */
@Component
public class AssignUserFixLabelStrategyImpl implements InitializingBean, AssignUserStrategy {
    @Override
    public List<String> handle(Node node, String rootUserId, Map<String, Object> variables, String tenantId) {
        SuperUserNode superUserNode= (SuperUserNode) node;

        List<String> assignList=new ArrayList<>();


        List<List<String>> labelIdList = superUserNode.getLabelIdList();
        List<UserPropertyDto> userPropertyDtoList = BizHttpUtil.queryUserPropertyListByLabelIdList(labelIdList, tenantId).getData();


        for (List<String> l : labelIdList) {
            List<UserPropertyDto> dtoList =
                    userPropertyDtoList.stream()
                            .filter(w -> StrUtil.equals(w.getLabelGroupId(), l.get(0)))
                            .filter(w -> StrUtil.equals(w.getLabelId(), l.get(1)))
                            .collect(Collectors.toList());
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
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.FIX_LABEL);

    }
}

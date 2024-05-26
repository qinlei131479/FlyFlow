package cc.flyflow.core.node.impl;

import cc.flyflow.common.constants.ProcessInstanceConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.core.node.AssignUserStrategy;
import cc.flyflow.core.utils.BizHttpUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 直属领导
 * @author Huijun Zhao
 * @description
 * @date 2023-07-07 13:42
 */
@Component
public class AssignParentMultiLevelLeaderStrategyImpl implements InitializingBean, AssignUserStrategy {
    @Override
    public List<String> handle(Node node, String rootUserId, Map<String, Object> variables, String tenantId) {

        SuperUserNode superUserNode= (SuperUserNode) node;

        Boolean querySortAsc = superUserNode.getQuerySortAsc();
        Integer level = superUserNode.getDeptLeaderLevel();

        List<String> userIdList=new ArrayList<>();
        if(querySortAsc){
            List<String> data = BizHttpUtil.queryParentLeaderIdUntilFixLevel(rootUserId,level,tenantId ).getData();
            userIdList.addAll(data);

        }else{
            List<String> data = BizHttpUtil.queryChildIdListUntilFixLevel(rootUserId, level, tenantId).getData();
            userIdList.addAll(data);
        }




        return userIdList;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(ProcessInstanceConstant.AssignedTypeClass.PARENT_MULTI_LEVEL__LEADER);

    }
}

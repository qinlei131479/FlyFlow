package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.biz.utils.UserUtil;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.service.biz.IRemoteService;
import cc.flyflow.common.utils.FlowUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zhj
 */
@Component
@Slf4j
public class ParentLeaderStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.PARENT_LEADER);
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

        return TenantUtil.setAndReverse(processTenantId, () -> {
            SuperUserNode superUserNode = (SuperUserNode) node;

            Boolean querySortAsc = superUserNode.getQuerySortAsc();
            Integer level = superUserNode.getDeptLeaderLevel();
            //发起人
            String startUserId = FlowUtil.getStartUserId(paramMap);
            if (StrUtil.isBlank(startUserId)) {
                startUserId = UserUtil.getCurrentUserId();
            }
            IRemoteService bean = SpringUtil.getBean(IRemoteService.class);
            List<String> userIdList = new ArrayList<>();

            if (querySortAsc) {
                String data = bean.queryParentLeaderIdAtFixLevel(startUserId, level).getData();
                if (StrUtil.isNotBlank(data)) {
                    userIdList.add(data);
                }
            } else {
                List<String> data = bean.queryChildIdListAtFixLevel(startUserId, level).getData();
                userIdList.addAll(data);
            }

            //返回的数据
            List<NodeUser> dataList = new ArrayList<>();

            for (String s : userIdList) {
                NodeUser nodeUser =
                        NodeUser.builder().id(s).tenantId(processTenantId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                dataList.add(nodeUser);
            }


            return dataList;
        });


    }
}

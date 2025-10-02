package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.inner.api.api.biz.BizApi;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.inner.api.utils.UserUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cn.hutool.core.text.CharSequenceUtil;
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

        SuperUserNode superUserNode = (SuperUserNode) node;

        Boolean querySortAsc = superUserNode.getQuerySortAsc();
        Integer level = superUserNode.getDeptLeaderLevel();
        //发起人
        String startUserId = FlowUtil.getStartUserId(paramMap);
        if (CharSequenceUtil.isBlank(startUserId)) {
            startUserId = UserUtil.getCurrentUserId();
        }
        BizApi bean = SpringUtil.getBean(BizApi.class);
        List<String> userIdList = new ArrayList<>();

        if (querySortAsc.booleanValue()) {
            String data = bean.queryParentLeaderIdAtFixLevel(startUserId, level).getData();
            if (CharSequenceUtil.isNotBlank(data)) {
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


    }
}

package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.OTHER_NODE_SELECT_KEY;

@Component
@Slf4j
public class OtherNodeSelectStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.OTHER_NODE_SELECT);
    }

    /**
     * 处理评论显示
     *
     * @param superUserNode
     * @param processInstanceId
     * @param paramMap
     * @param flowId
     * @param tenantId
     * @param processTenantId
     * @param mainNodeId
     */
    @Override
    public List<NodeUser> handle(SuperUserNode superUserNode, String processInstanceId,
                                 Map<String, Object> paramMap, String flowId, String tenantId, String processTenantId, String mainNodeId) {

        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();

        //发起人自选
        Object variable = paramMap.get(CharSequenceUtil.format(OTHER_NODE_SELECT_KEY, mainNodeId));
        if (variable == null) {
            variable = new ArrayList<>();
        }
        List<NodeUser> nodeUserDtos = JsonUtil.parseArray(JsonUtil.toJSONString(variable), NodeUser.class);

        List<String> collect = nodeUserDtos.stream().map(NodeUser::getId).toList();
        for (String uid : collect) {
            NodeUser nodeUser =
                    NodeUser.builder().id(uid).tenantId(processTenantId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
            dataList.add(nodeUser);
        }
        return dataList;

    }
}

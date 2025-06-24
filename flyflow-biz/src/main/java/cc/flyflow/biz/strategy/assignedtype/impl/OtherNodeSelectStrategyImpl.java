package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.common.utils.TenantUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.OTHER_NODE_SELECT_KEY;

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
        return TenantUtil.setAndReverse(processTenantId,()-> {

            //返回的数据
            List<NodeUser> dataList = new ArrayList<>();

            //发起人自选
            Object variable = paramMap.get(StrUtil.format(OTHER_NODE_SELECT_KEY, node.getId()));
            if (variable == null) {
                variable = new ArrayList<>();
            }
            List<NodeUser> nodeUserDtos = JsonUtil.parseArray(JsonUtil.toJSONString(variable), NodeUser.class);

            List<String> collect = nodeUserDtos.stream().map(NodeUser::getId).collect(Collectors.toList());
            for (String uid : collect) {
                NodeUser nodeUser =
                        NodeUser.builder().id(uid).tenantId(processTenantId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                dataList.add(nodeUser);
            }
            return dataList;
        });
    }
}

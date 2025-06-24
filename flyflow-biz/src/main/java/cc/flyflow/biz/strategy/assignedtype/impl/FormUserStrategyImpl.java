package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.constants.NodeUserTypeEnum;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.NodeUser;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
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

/**
 * @author zhj
 */
@Component
@Slf4j
public class FormUserStrategyImpl implements ApprovalNodeAssignedTypeStrategy, InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        afterPropertiesSet(FlyFlowConstant.AssignedTypeClass.FORM_USER);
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

            SuperUserNode superUserNode = (SuperUserNode) node;
            //返回的数据
            List<NodeUser> dataList = new ArrayList<>();

            //表单人员
            String formUser = superUserNode.getFormUserId();

            Object o = paramMap.get(formUser);
            if (o != null) {
                String jsonString = JsonUtil.toJSONString(o);
                if (StrUtil.isNotBlank(jsonString)) {
                    List<NodeUser> nodeUserDtoList = JsonUtil.parseArray(jsonString, NodeUser.class);
                    List<String> userIdList =
                            nodeUserDtoList.stream().map(NodeUser::getId).collect(Collectors.toList());
                    for (String uid : userIdList) {
                        NodeUser nodeUser =
                                NodeUser.builder().id(uid).tenantId(processTenantId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                        dataList.add(nodeUser);
                    }
                }
            }

            return dataList;
        });

    }
}

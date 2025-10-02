package cc.flyflow.biz.strategy.assignedtype.impl;

import cc.flyflow.biz.strategy.assignedtype.ApprovalNodeAssignedTypeStrategy;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeUserTypeEnum;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.text.CharSequenceUtil;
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


        SuperUserNode superUserNode = (SuperUserNode) node;
        //返回的数据
        List<NodeUser> dataList = new ArrayList<>();

        //表单人员
        String formUser = superUserNode.getFormUserId();

        Object o = paramMap.get(formUser);
        if (o != null) {
            String jsonString = JsonUtil.toJSONString(o);
            if (CharSequenceUtil.isNotBlank(jsonString)) {
                List<NodeUser> nodeUserDtoList = JsonUtil.parseArray(jsonString, NodeUser.class);
                List<String> userIdList =
                        nodeUserDtoList.stream().map(NodeUser::getId).toList();
                for (String uid : userIdList) {
                    NodeUser nodeUser =
                            NodeUser.builder().id(uid).tenantId(processTenantId).type(NodeUserTypeEnum.USER.getValue()).containChildrenDept(false).build();
                    dataList.add(nodeUser);
                }
            }
        }

        return dataList;


    }
}

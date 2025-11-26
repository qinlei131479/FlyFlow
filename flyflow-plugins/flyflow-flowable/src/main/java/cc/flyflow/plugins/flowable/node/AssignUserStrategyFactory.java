package cc.flyflow.plugins.flowable.node;

import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
/**
 * @author: xiaoge
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AssignUserStrategyFactory {


    /**
     * 处理审批人的问题,获取审批人id
     *
     * @param node
     * @param rootUserId
     * @param variables
     * @param tenantId
     * @param type
     * @param processInstanceId
     * @param flowId
     * @param mainNodeId
     * @return
     */
    public static List<String> getUserIdList(SuperUserNode node, String rootUserId, Map<String, Object> variables, String tenantId,
                                             Integer type, String processInstanceId, String flowId, String mainNodeId) {


        cc.flyflow.inner.api.dto.request.AssignUserParamDto assignUserParamDto = new cc.flyflow.inner.api.dto.request.AssignUserParamDto();
        assignUserParamDto.setParamMap(variables);
        assignUserParamDto.setNode(node);
        assignUserParamDto.setType(type);
        assignUserParamDto.setProcessInstanceId(processInstanceId);
        assignUserParamDto.setRootUserId(rootUserId);
        assignUserParamDto.setFlowId(flowId);
        assignUserParamDto.setMainNodeId(mainNodeId);

        return BizHttpUtil.queryAssignUserIdList(assignUserParamDto, tenantId);
    }


}

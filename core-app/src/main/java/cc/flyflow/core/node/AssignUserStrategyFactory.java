package cc.flyflow.core.node;

import cc.flyflow.common.dto.AssignUserParamDto;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.core.utils.BizHttpUtil;

import java.util.List;
import java.util.Map;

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
     * @return
     */
    public static List<String> getUserIdList(Node node, String rootUserId, Map<String, Object> variables, String tenantId,
                                       Integer type, String processInstanceId, String flowId){


        AssignUserParamDto assignUserParamDto = new AssignUserParamDto();
        assignUserParamDto.setParamMap(variables);
        assignUserParamDto.setNode(node);
        assignUserParamDto.setType(type);
        assignUserParamDto.setProcessInstanceId(processInstanceId);
        assignUserParamDto.setRootUserId(rootUserId);
        assignUserParamDto.setFlowId(flowId);

        return BizHttpUtil.queryAssignUserIdList(assignUserParamDto,tenantId);
    }




}

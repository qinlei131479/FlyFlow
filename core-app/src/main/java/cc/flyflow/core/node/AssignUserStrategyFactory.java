package cc.flyflow.core.node;

import cc.flyflow.common.dto.AssignUserParamDto;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.core.utils.BizHttpUtil;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AssignUserStrategyFactory {

    private static final Map<Integer, AssignUserStrategy> STRATEGY_CONCURRENT_HASH_MAP = new ConcurrentHashMap<>();

    /**
     * 提供获取策略的方法
     *
     * @param key
     * @return
     */
    public static AssignUserStrategy getStrategy(Integer key) {
        AssignUserStrategy sendService = STRATEGY_CONCURRENT_HASH_MAP.get(key);
        return sendService;
    }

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


    /**
     * 在Bean属性初始化后执行该方法
     *
     * @param key                  批次类型枚举
     * @param assignUserStrategy 表达式处理接口
     */
    public static void register(Integer key, AssignUserStrategy assignUserStrategy) {
        STRATEGY_CONCURRENT_HASH_MAP.put(key, assignUserStrategy);
    }



}

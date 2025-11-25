package cc.flyflow.plugins.flowable.strategy.usernode;

import cc.flyflow.plugins.flowable.node.AssignUserStrategyFactory;
import cc.flyflow.plugins.flowable.param.ParamDataStoreFactory;
import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Nobody;
import cc.flyflow.inner.api.dto.node.parent.SuperUserNode;
import cc.flyflow.outer.api.constants.ApproveAssignUserExceptionBizTypeEnum;
import cc.flyflow.outer.api.constants.ApproveAssignUserExceptionTypeEnum;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.NodeTypeEnum;
import cc.flyflow.outer.api.dto.ProcessInstanceAssignUserRecordParamDto;
import cc.flyflow.outer.api.dto.task.ProcessInstanceAssignUserExceptionRecordParamDto;
import cc.flyflow.outer.api.dto.third.UserDto;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;

import java.util.*;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.CROSS_ASSIGNEE_SPLIT_SYMBOL;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.ASSIGNEE_LIST;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.NODE_JUMP_KEY_LOCAL;

/**
 * 节点策略
 */
public interface NodeStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(Integer key) {
        NodeStrategyFactory.register(key, this);
    }

    /**
     * 返回执行人id列表
     *
     * @param execution
     * @param uIdex
     * @return
     */
    List<String> resolveAssignee(DelegateExecution execution, Integer uIdex);


    /**
     * 根据不同节点 处理发起人为空的场景
     *
     * @param node
     * @param flowId
     * @param tenantId
     * @return
     */
    default List<String> handleEmptyAssign(SuperUserNode node, String flowId, String tenantId) {
        Nobody nobody = node.getNobody();
        return FlowableUtils.handleNobodyAssign(nobody, flowId, tenantId, node);
    }

    /**
     * 处理审批人和发起人一致的情况
     *
     * @param userIdList    已经计算出来的用户id列表
     * @param flowId
     * @param execution
     * @param mainNodeId
     * @param nodeName
     * @param superUserNode
     * @return
     */
    default void handleSameAsStarter(List<String> userIdList, String rootUserId, String flowId,
                                     DelegateExecution execution, String mainNodeId, String nodeName, SuperUserNode superUserNode) {
    }

    /**
     * 处理流程中人员去重的数据
     *
     * @param userIdList
     * @param rootUserId
     * @param flowId
     * @param execution
     * @param mainNodeId
     * @param nodeName
     * @param nodeId
     */
    default void handleSameAtFlow(List<String> userIdList, String rootUserId, String flowId,
                                  DelegateExecution execution, String mainNodeId, String nodeName, String nodeId) {
    }

    /**
     * 处理通用的发起人问题
     *
     * @param execution
     * @return
     */
    default List<String> resolveCommonAssignee(DelegateExecution execution) {


        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

        String executionId = execution.getId();


        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String tenantId = execution.getTenantId();


        String flowId = entity.getProcessDefinitionKey();
        String nodeId = entity.getActivityId();
        String processInstanceId = entity.getProcessInstanceId();

        ExecutionEntityImpl parent = entity.getParent();

        if (parent.isMultiInstanceRoot()) {

            Object assignee = runtimeService.getVariableLocal(parent.getId(), ASSIGNEE_LIST);


            if (assignee != null) {
                return (List<String>) assignee;
            }
        }


        //执行人集合
        Set<String> assignSet = new LinkedHashSet<>();


        //发起人
        String rootUserId = FlowableUtils.getStartUserId(execution);

        //节点数据
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);

        Assert.notNull(node,"节点不能为空");
        SuperUserNode superUserNode = (SuperUserNode) node;

        if (node != null) {




            Map<String, Object> variables = execution.getVariables();

            Integer assignedType = superUserNode.getAssignedType();

            //通过策略实现查询用户id的功能
            List<String> userIdList = AssignUserStrategyFactory.getUserIdList(superUserNode, rootUserId,
                    variables, tenantId, assignedType, processInstanceId, flowId, nodeId);


            //处理发起人和审批人一致的问题
            //跨租户的排除 因为 跨租户的 是指定人员 一般都一个
            if (!NodeTypeEnum.isCrossTenant(node.getType())) {
                handleSameAsStarter(userIdList, rootUserId, flowId, execution, node.getId(), node.getNodeName(), superUserNode);
            }

            //从上级节点驳回的节点
            Object rejectParentId = execution.getVariableLocal(NODE_JUMP_KEY_LOCAL);


            Map<String, Object> variablesLocal = execution.getVariablesLocal();
            StaticLog.info("当前节点是从：{}从节点：{} 驳回的 executionid:{} 执行本地变量：{}", nodeId, rejectParentId, execution.getId(),
                    JsonUtil.toJSONString(variablesLocal));

            //处理是否去重的问题

            //驳回的 不考虑
            if (CharSequenceUtil.isBlank(Convert.toStr(rejectParentId))) {
                //跨租户的排除 因为 跨租户的 是指定人员 一般都一个
                if (!NodeTypeEnum.isCrossTenant(node.getType())) {
                    handleSameAtFlow(userIdList, rootUserId, flowId, execution, node.getId(), node.getNodeName(), null);
                }
            }
            assignSet.addAll(userIdList);

        } else {
            //默认值
            throw new BusinessException("没有找到节点信息:"+nodeId);
        }

        if (CollUtil.isEmpty(assignSet)) {
            StaticLog.info("没有找到执行人 开始设置默认执行人");
            List<String> list = handleEmptyAssign(superUserNode, flowId, tenantId);
            StaticLog.info("设置默认执行人：{}", JsonUtil.toJSONString(list));
            if (CollUtil.isNotEmpty(list)) {
                assignSet.addAll(list);
            }
        }
        List<String> userIdList = null;
        if (node == null) {
            userIdList = new ArrayList<>(assignSet);
        } else {
            //设置代理人
            Object nodeUniqueIdObj = runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.NODE_UNIQUE_ID);
            Object mainNodeUniqueIdObj = runtimeService.getVariableLocal(executionId, FlyFlowConstant.VariableKey.MAIN_NODE_UNIQUE_ID);
            userIdList = handleAgentUser(node, assignSet, tenantId, flowId, processInstanceId, (String) nodeUniqueIdObj, (String)mainNodeUniqueIdObj);
        }


        if (entity.isMultiInstanceRoot()) {
            runtimeService.setVariableLocal(executionId, ASSIGNEE_LIST, userIdList);
            StaticLog.info("执行人变量存入到私有变量中:{}----{}", executionId, JsonUtil.toJSONString(userIdList));
        }

        return userIdList;
    }

    /**
     * 处理代理人
     *
     * @param node
     * @param assignSet
     * @param processTenantId
     * @param nodeUniqueId
     * @param mainNodeUniqueId
     * @return
     */
    default List<String> handleAgentUser(Node node, Set<String> assignSet, String processTenantId, String flowId,
                                         String processInstanceId, String nodeUniqueId, String mainNodeUniqueId) {
        List<String> userIdList = new ArrayList<>(assignSet);

        StaticLog.info("设置执行人 assignSet={}", userIdList);
        if (CollUtil.isEmpty(assignSet)) {
            return userIdList;
        }
        //查看是否有代理人
        Map<String, String> agentMap = new HashMap<>();
        if (NodeTypeEnum.isCrossTenant(node.getType())) {
            //跨租户
            String s = userIdList.get(0);
            List<String> split = CharSequenceUtil.split(s, FlyFlowConstant.CROSS_ASSIGNEE_SPLIT_SYMBOL);

            Map<String, String> userMap = BizHttpUtil.queryAgentUserMap(CollUtil.newHashSet(split.get(1)), split.get(0));
            for (Map.Entry<String, String> entry : userMap.entrySet()) {
                agentMap.put(CharSequenceUtil.format("{}{}{}", split.get(0), CROSS_ASSIGNEE_SPLIT_SYMBOL, entry.getKey()), CharSequenceUtil.format("{}{}{}", split.get(0), CROSS_ASSIGNEE_SPLIT_SYMBOL, entry.getValue()));

            }

        } else {
            Map<String, String> userMap = BizHttpUtil.queryAgentUserMap(assignSet, processTenantId);
            agentMap.putAll(userMap);
        }

        for (Map.Entry<String, String> entry : agentMap.entrySet()) {
            //被代理人
            String key = entry.getKey();

            //代理人
            String value = entry.getValue();
            int index = userIdList.indexOf(key);

            //删除人员
            userIdList.remove(key);
            //添加一个被删除的记录
            if (NodeTypeEnum.isCrossTenant(node.getType())) {
                List<String> keySplit = CharSequenceUtil.split(key, CROSS_ASSIGNEE_SPLIT_SYMBOL);
                List<String> valueSplit = CharSequenceUtil.split(value, CROSS_ASSIGNEE_SPLIT_SYMBOL);
                saveRemovedUserToBiz(keySplit.get(1), flowId, processInstanceId, node.getId(), keySplit.get(0),
                        processTenantId, nodeUniqueId, node.getNodeName(), node.getId(), mainNodeUniqueId);
                //添加代理记录
                //查询代理人信息
                UserDto userDto = BizHttpUtil.queryUserInfo(valueSplit.get(1), valueSplit.get(0));
                if (userDto != null) {
                    saveAssignUserExceptionRecord(keySplit.get(1), flowId, processInstanceId, node.getId(), processTenantId, ApproveAssignUserExceptionTypeEnum.USER_AGENT.getValue(), CharSequenceUtil.format("由代理人『{}』处理", userDto.getName()), processTenantId, ApproveAssignUserExceptionBizTypeEnum.AGENT_USER.getValue(), valueSplit.get(0), nodeUniqueId, node.getId(), mainNodeUniqueId);
                }
            } else {
                saveRemovedUserToBiz(key, flowId, processInstanceId, node.getId(), processTenantId, processTenantId, nodeUniqueId, node.getNodeName(), node.getId(), mainNodeUniqueId);
                //添加代理记录
                //查询代理人信息
                UserDto userDto = BizHttpUtil.queryUserInfo(value, processTenantId);
                if (userDto != null) {
                    saveAssignUserExceptionRecord(key, flowId, processInstanceId, node.getId(), processTenantId, ApproveAssignUserExceptionTypeEnum.USER_AGENT.getValue(), CharSequenceUtil.format("由代理人『{}』处理", userDto.getName()), value, ApproveAssignUserExceptionBizTypeEnum.AGENT_USER.getValue(), processTenantId, nodeUniqueId, node.getId(), mainNodeUniqueId);
                }
            }


            if (assignSet.contains(value)) {
                //代理人已经是审批人了 那就不用管了
                continue;
            }


            userIdList.add(index, value);


        }

        if (CollUtil.isNotEmpty(agentMap)) {

            StaticLog.info("设置代理人之后  执行人assignSet={}", userIdList);

        }
        return userIdList;
    }

    default void saveRemovedUserToBiz(String userId, String flowId, String processInstanceId, String nodeId,
                                      String tenantId, String processTenantId, String nodeUniqueId, String nodeName, String mainNodeId, String mainNodeUniqueId) {
        ProcessInstanceAssignUserRecordParamDto processInstanceAssignUserRecordParamDto = new ProcessInstanceAssignUserRecordParamDto();
        processInstanceAssignUserRecordParamDto.setFlowId(flowId);
        processInstanceAssignUserRecordParamDto.setProcessInstanceId(processInstanceId);

        processInstanceAssignUserRecordParamDto.setNodeId(nodeId);
        processInstanceAssignUserRecordParamDto.setNodeUniqueId(nodeUniqueId);
        processInstanceAssignUserRecordParamDto.setUserId(userId);
        processInstanceAssignUserRecordParamDto.setTaskId(null);
        processInstanceAssignUserRecordParamDto.setNodeName(nodeName);

        processInstanceAssignUserRecordParamDto.setTenantId(tenantId);
        processInstanceAssignUserRecordParamDto.setProcessTenantId(processTenantId);
        processInstanceAssignUserRecordParamDto.setAuto(true);
        processInstanceAssignUserRecordParamDto.setMainNodeId(mainNodeId);
        processInstanceAssignUserRecordParamDto.setMainNodeUniqueId(mainNodeUniqueId);

        BizHttpUtil.addCanceledTask(processInstanceAssignUserRecordParamDto, tenantId);
    }

    default void saveAssignUserExceptionRecord(String userId, String flowId,
                                               String processInstanceId,
                                               String nodeId,
                                               String processTenantId, int type,
                                               String content, String targetUserId,
                                               int bizType, String tenantId, String nodeUniqueId, String mainNodeId, String mainNodeUniqueId) {
        //记录异常日志
        ProcessInstanceAssignUserExceptionRecordParamDto processInstanceAssignUserExceptionRecordParamDto = new ProcessInstanceAssignUserExceptionRecordParamDto();
        processInstanceAssignUserExceptionRecordParamDto.setFlowId(flowId);
        processInstanceAssignUserExceptionRecordParamDto.setProcessInstanceId(processInstanceId);
        processInstanceAssignUserExceptionRecordParamDto.setNodeId(nodeId);
        processInstanceAssignUserExceptionRecordParamDto.setUserId(userId);
        processInstanceAssignUserExceptionRecordParamDto.setTaskId(null);
        processInstanceAssignUserExceptionRecordParamDto.setTenantId(tenantId);
        processInstanceAssignUserExceptionRecordParamDto.setProcessTenantId(processTenantId);
        processInstanceAssignUserExceptionRecordParamDto.setType(type);
        processInstanceAssignUserExceptionRecordParamDto.setTenantId(tenantId);
        processInstanceAssignUserExceptionRecordParamDto.setContent(content);
        processInstanceAssignUserExceptionRecordParamDto.setBizType(bizType);
        processInstanceAssignUserExceptionRecordParamDto.setTargetUserId(targetUserId);
        processInstanceAssignUserExceptionRecordParamDto.setNodeUniqueId(nodeUniqueId);
        processInstanceAssignUserExceptionRecordParamDto.setMainNodeId(mainNodeId);
        processInstanceAssignUserExceptionRecordParamDto.setMainNodeUniqueId(mainNodeUniqueId);
        BizHttpUtil.addAssignUserExceptionRecord(processInstanceAssignUserExceptionRecordParamDto, tenantId);
    }
}

package cc.flyflow.core.strategy.usernode;

import cc.flyflow.common.dto.flow.Nobody;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.dto.flow.node.parent.SuperUserNode;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.core.node.AssignUserStrategyFactory;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.*;

import static cc.flyflow.common.constants.FlyFlowConstant.RedisKeyClass.APPROVE_ASSIGNEE;
import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.NODE_JUMP_KEY_LOCAL;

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
     * @param execution
     * @return
     */
    List<String> resolveAssignee(DelegateExecution execution);

    /**
     * 查询处理人为空的配置
     * @param node 节点
     * @return
     */
    Nobody getNobody(Node node);
    /**
     * 根据不同节点 处理发起人为空的场景
     * @param node
     * @param flowId
     * @param tenantId
     * @return
     */
    default List<String> handleEmptyAssign(Node node, String flowId, String tenantId) {
        Nobody nobody = getNobody(node);
        return FlowableUtils.handleNobodyAssign(nobody, flowId, tenantId);
    }

    /**
     * 处理审批人和发起人一致的情况
     *
     * @param userIdList         已经计算出来的用户id列表
     * @param node         节点
     * @param flowId
     * @param flowUniqueId
     * @param execution
     * @return
     */
    default void handleSameAsStarter(Node node,List<String> userIdList,String rootUserId,String flowId,
                                             String flowUniqueId,DelegateExecution execution){
    }

    /**
     * 处理流程中人员去重的数据
     * @param node
     * @param userIdList
     * @param rootUserId
     * @param flowId
     * @param flowUniqueId
     * @param execution
     */
    default void handleSameAtFlow(Node node,List<String> userIdList,String rootUserId,String flowId,
                                             String flowUniqueId,DelegateExecution execution){
    }

    /**
     * 处理通用的发起人问题
     * @param execution
     * @return
     */
    default List<String> resolveCommonAssignee(DelegateExecution execution){

        RedisTemplate redisTemplate = SpringUtil.getBean(RedisTemplate.class);


        String executionId = execution.getId();
        ExecutionEntityImpl entity = (ExecutionEntityImpl) execution;

        String tenantId = execution.getTenantId();


        String flowId = entity.getProcessDefinitionKey();
        String nodeId = entity.getActivityId();
        String processInstanceId = entity.getProcessInstanceId();

        ExecutionEntityImpl parent = entity.getParent();

        String redisKey = StrUtil.format(APPROVE_ASSIGNEE, execution.getProcessInstanceId());
        if (parent.isMultiInstanceRoot()) {
            //判断在redis中缓存
            HashOperations hashOperations = redisTemplate.opsForHash();
            Object o = hashOperations.get(redisKey, parent.getId());
            StaticLog.info("上级id：{} redis存储的执行人：{}", parent.getId(), o);

            if (o != null) {
                return JsonUtil.toList(String.class, o);
            }
        }


        //执行人集合
        Set<String> assignSet = new LinkedHashSet<>();


        //发起人
        String rootUserId = FlowableUtils.getStartUserId(execution);

        //节点数据
        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, nodeId, tenantId);
        if (node != null) {

            String flowUniqueId = FlowableUtils.getFlowUniqueId(nodeId, flowId, processInstanceId, tenantId);

            SuperUserNode superUserNode = (SuperUserNode) node;

            Map<String, Object> variables = execution.getVariables();

            Integer assignedType = superUserNode.getAssignedType();

            //通过策略实现查询用户id的功能
            List<String> userIdList = AssignUserStrategyFactory.getUserIdList(node, rootUserId,
                    variables, tenantId, assignedType, processInstanceId, flowId);



            //处理发起人和审批人一致的问题

            handleSameAsStarter(node,userIdList,rootUserId,flowId,flowUniqueId,execution);

            //从上级节点驳回的节点
            Object rejectParentId = execution.getVariableLocal(NODE_JUMP_KEY_LOCAL);


            Map<String, Object> variablesLocal = execution.getVariablesLocal();
            StaticLog.info("当前节点是从：{}从节点：{} 驳回的 executionid:{} 执行本地变量：{}",nodeId,rejectParentId,execution.getId(),
                    JsonUtil.toJSONString(variablesLocal));

            //处理是否去重的问题

            if (StrUtil.isBlank(Convert.toStr(rejectParentId))) {
                handleSameAtFlow(node,userIdList,rootUserId,flowId,flowUniqueId,execution);
            }
            assignSet.addAll(userIdList);

        } else {
            //默认值
            StaticLog.error("设置执行人没有找到节点");
        }

        if (CollUtil.isEmpty(assignSet)) {
            StaticLog.info("没有找到执行人 开始设置默认执行人");
            List<String> list = handleEmptyAssign(node, flowId, tenantId);
            StaticLog.info("设置默认执行人：{}", JsonUtil.toJSONString(list));
            if (CollUtil.isNotEmpty(list)) {
                assignSet.addAll(list);
            }
        }

        StaticLog.info("设置执行人 assignSet={}", assignSet);
        if (entity.isMultiInstanceRoot()) {
            HashOperations hashOperations = redisTemplate.opsForHash();
            hashOperations.put(redisKey, executionId, JsonUtil.toJSONString(assignSet));

            //存储到db
            ParamDataStoreFactory.getInstance().saveAll(redisKey, executionId, JsonUtil.toJSONString(assignSet), tenantId);
        }

        ArrayList<String> strings = new ArrayList<>(assignSet);
        return strings;
    }



}

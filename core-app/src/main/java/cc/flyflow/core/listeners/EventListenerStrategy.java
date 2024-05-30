package cc.flyflow.core.listeners;

import cc.flyflow.common.dto.ProcessInstanceExecutionDto;
import cc.flyflow.core.node.NodeDataStoreFactory;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;
import cc.flyflow.common.dto.ProcessInstanceNodeRecordParamDto;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.utils.JsonUtil;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.Map;

import static cc.flyflow.common.constants.ProcessInstanceConstant.VariableKey.*;

/**
 * 节点单个条件处理器
 */
public interface EventListenerStrategy {

    /**
     * 策略注册方法
     *
     * @param key
     */
    default void afterPropertiesSet(String key) {
        EventListenerStrategyFactory.register(key, this);
    }


    /**
     * 处理数据
     *
     * @param event
     * @return
     */
    void handle(FlowableEvent event);


    default void saveStartEventContent(String flowId, String processInstanceId,
                                       String activityId, String activityName, String executionId,String tenantId,
                                       String parentExecutionId) {



        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);



        Map<String, Object> processVariables = runtimeService.getVariables(executionId);


        Node node = NodeDataStoreFactory.getInstance().getNode(flowId, activityId, tenantId);
        ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto = new ProcessInstanceNodeRecordParamDto();
        processInstanceNodeRecordParamDto.setFlowId(flowId);
        processInstanceNodeRecordParamDto.setProcessInstanceId(processInstanceId);
        processInstanceNodeRecordParamDto.setData(JsonUtil.toJSONString(processVariables));
        processInstanceNodeRecordParamDto.setNodeId(activityId);
        String parentNodeId = MapUtil.getStr(processVariables, StrUtil.format(NODE_JUMP_KEY, activityId));
        processInstanceNodeRecordParamDto.setParentNodeId(parentNodeId);
        RedisTemplate redisTemplate = SpringUtil.getBean("redisTemplate",RedisTemplate.class);
        if (StrUtil.isNotBlank(parentNodeId)) {
            //跳转过来的
            String s = IdUtil.fastSimpleUUID();
            ZSetOperations zSetOperations = redisTemplate.opsForZSet();
            zSetOperations.add(StrUtil.format(REDIS_KEY_OF_FLOW_UNIQUE_ID,processInstanceId),StrUtil.format(
                    "{}||||{}",activityId,s),
                    System.currentTimeMillis());
            processInstanceNodeRecordParamDto.setFlowUniqueId(s);
        } else {

            String flowUniqueId = FlowableUtils.getFlowUniqueId(activityId, flowId,
                    processInstanceId, tenantId);

            processInstanceNodeRecordParamDto.setFlowUniqueId(flowUniqueId);

        }

        //是否收到自动跳转回去的节点id
        String autoJumpBackNodeId = MapUtil.getStr(processVariables, StrUtil.format(REJECT_PASS_AUTO_BACK_KEY,
                activityId));
        processInstanceNodeRecordParamDto.setAutoJumpToNodeId(autoJumpBackNodeId);

        if (node != null) {

            processInstanceNodeRecordParamDto.setNodeType((node.getType()));

        }
        processInstanceNodeRecordParamDto.setNodeName(activityName);
        processInstanceNodeRecordParamDto.setExecutionId(executionId);
        processInstanceNodeRecordParamDto.setTenantId(tenantId);
        BizHttpUtil.startNodeEvent(processInstanceNodeRecordParamDto, tenantId);

        //保存执行信息
        ProcessInstanceExecutionDto processInstanceExecutionDto = new ProcessInstanceExecutionDto();
        processInstanceExecutionDto.setExecutionId(executionId);
        processInstanceExecutionDto.setParentIdExecutionId(parentExecutionId);
        processInstanceExecutionDto.setProcessInstanceId(processInstanceId);
        processInstanceExecutionDto.setNodeId(activityId);
        processInstanceExecutionDto.setTenantId(tenantId);
        processInstanceExecutionDto.setFlowId(flowId);
        BizHttpUtil.saveExecution(processInstanceExecutionDto, tenantId);
        StaticLog.info("节点开始了： {} {}  {} ",flowId,executionId,activityName);

        //设置到流程执行本地变量里
        if(StrUtil.isNotBlank(autoJumpBackNodeId)) {
            runtimeService.setVariableLocal(executionId, StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, activityId), autoJumpBackNodeId);
        }

        //清除变量
        runtimeService.removeVariable(executionId, StrUtil.format(NODE_JUMP_KEY, activityId));
//        runtimeService.removeVariable(executionId, StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, activityId));
    }

}

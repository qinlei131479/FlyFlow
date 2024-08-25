package cc.flyflow.core.listeners;

import cc.flyflow.common.constants.FlyFlowConstant;
import cc.flyflow.common.dto.FlowSettingDto;
import cc.flyflow.common.dto.ProcessInstanceExecutionDto;
import cc.flyflow.common.dto.ProcessInstanceNodeRecordParamDto;
import cc.flyflow.common.dto.flow.HttpSetting;
import cc.flyflow.common.dto.flow.HttpSettingData;
import cc.flyflow.common.dto.flow.Node;
import cc.flyflow.common.utils.HttpUtil;
import cc.flyflow.common.utils.JsonUtil;
import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.core.utils.BizHttpUtil;
import cc.flyflow.core.utils.FlowableUtils;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cc.flyflow.common.constants.FlyFlowConstant.VariableKey.*;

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

    /**
     * 保存流程结束事件
     *
     * @param flowId
     * @param processInstanceId
     * @param activityId
     * @param activityName
     * @param executionId
     * @param tenantId
     * @param variables
     */
    default void saveNodeEndEventContent(String flowId, String processInstanceId,
                                         String activityId, String activityName, String executionId, String tenantId,
                                         Map<String, Object> variables) {
        ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto = new ProcessInstanceNodeRecordParamDto();
        processInstanceNodeRecordParamDto.setFlowId(flowId);
        processInstanceNodeRecordParamDto.setExecutionId(executionId);
        processInstanceNodeRecordParamDto.setProcessInstanceId(processInstanceId);
        processInstanceNodeRecordParamDto.setData(JsonUtil.toJSONString(variables));
        processInstanceNodeRecordParamDto.setNodeId(activityId);
        processInstanceNodeRecordParamDto.setNodeName(activityName);
        processInstanceNodeRecordParamDto.setTenantId(tenantId);
        BizHttpUtil.endNodeEvent(processInstanceNodeRecordParamDto, tenantId);

        StaticLog.info("节点结束了： {} {}  {}", flowId, executionId, activityName);
        FlowElement flowNode = FlowableUtils.getFlowNode(processInstanceId, activityId);
        String isEndNode = FlowableUtils.getValueFromExtension(flowNode, FlyFlowConstant.VariableKey.IS_NODE_END_KEY);
        StaticLog.info("节点：{} {} 是否是结束节点：{}", activityId, activityName, isEndNode);
        if (Convert.toBool(isEndNode, false)) {

            RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);

            FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(flowId, tenantId).getData();
            HttpSetting backNodeNotify = flowSettingDto.getBackNodeNotify();
            if (backNodeNotify != null && backNodeNotify.getEnable()) {


                //原始的节点id
                String oriNodeId = FlowableUtils.getNodeIdFromExtension(flowNode);
                HashMap<String, Object> extraMap = MapUtil.newHashMap();
                extraMap.put("oriNodeId", oriNodeId);
                String result = HttpUtil.flowExtenstionHttpRequest(backNodeNotify, variables, flowId, processInstanceId, null, null, extraMap,
                        tenantId, activityId, MapUtil.getInt(variables, FlyFlowConstant.VariableKey.NODE_TYPE));

                if (StrUtil.isNotBlank(result)) {
                    Map<String, Object> resultMap = JsonUtil.parseObject(result, new JsonUtil.TypeReference<Map<String, Object>>() {
                    });
                    List<HttpSettingData> resultSetting = backNodeNotify.getResult();
                    for (HttpSettingData httpSettingData : resultSetting) {


                        BeanPath beanPath = new BeanPath(httpSettingData.getField());
                        Object o = beanPath.get(resultMap);


                        runtimeService.setVariable(processInstanceId, httpSettingData.getValue(), o);
                    }
                }

            }
        }
    }

    /**
     * 保存流程节点开始事件
     *
     * @param flowId
     * @param processInstanceId
     * @param activityId
     * @param activityName
     * @param executionId
     * @param tenantId
     * @param parentExecutionId
     * @param nodeType
     */
    default void saveNodeStartEventContent(String flowId, String processInstanceId,
                                           String activityId, String activityName, String executionId, String tenantId,
                                           String parentExecutionId, Integer nodeType) {

        FlowElement flowNode = FlowableUtils.getFlowNode(processInstanceId, activityId);
        String isStartNode = FlowableUtils.getValueFromExtension(flowNode, FlyFlowConstant.VariableKey.IS_NODE_START_KEY);
        StaticLog.info("节点：{} {} 是否是开始节点：{}", activityId, activityName, isStartNode);

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        Map<String, Object> processVariables = runtimeService.getVariables(executionId);
        if (Convert.toBool(isStartNode, false)) {

            FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(flowId, tenantId).getData();
            HttpSetting frontNodeNotify = flowSettingDto.getFrontNodeNotify();
            if (frontNodeNotify != null && frontNodeNotify.getEnable()) {


                String oriNodeId = FlowableUtils.getNodeIdFromExtension(flowNode);
                HashMap<String, Object> extraMap = MapUtil.newHashMap();
                extraMap.put("oriNodeId", oriNodeId);

                String result = HttpUtil.flowExtenstionHttpRequest(frontNodeNotify, processVariables, flowId, processInstanceId, null,
                        null, extraMap,
                        tenantId, activityId, nodeType);

                if (StrUtil.isNotBlank(result)) {
                    Map<String, Object> resultMap = JsonUtil.parseObject(result, new JsonUtil.TypeReference<Map<String, Object>>() {
                    });
                    List<HttpSettingData> resultSetting = frontNodeNotify.getResult();
                    for (HttpSettingData httpSettingData : resultSetting) {

                        BeanPath beanPath = new BeanPath(httpSettingData.getField());
                        Object o = beanPath.get(resultMap);


                        runtimeService.setVariable(processInstanceId, httpSettingData.getValue(),o);
                    }
                }

            }
        }

        Node node = ParamDataStoreFactory.getInstance().getNode(flowId, activityId, tenantId);
        ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto = new ProcessInstanceNodeRecordParamDto();
        processInstanceNodeRecordParamDto.setFlowId(flowId);
        processInstanceNodeRecordParamDto.setProcessInstanceId(processInstanceId);
        processInstanceNodeRecordParamDto.setData(JsonUtil.toJSONString(processVariables));
        processInstanceNodeRecordParamDto.setNodeId(activityId);
        String parentNodeId = MapUtil.getStr(processVariables, StrUtil.format(NODE_JUMP_KEY, activityId));
        processInstanceNodeRecordParamDto.setParentNodeId(parentNodeId);
        RedisTemplate redisTemplate = SpringUtil.getBean(RedisTemplate.class);
        if (StrUtil.isNotBlank(parentNodeId)) {
            if(StrUtil.isNotBlank(parentNodeId)){
                //从上级节点跳转过来的 存储到本地变量
                runtimeService.setVariableLocal(executionId, NODE_JUMP_KEY_LOCAL, parentNodeId);
            }


            //跳转过来的
            String s = IdUtil.fastSimpleUUID();
            ZSetOperations zSetOperations = redisTemplate.opsForZSet();
            String redisKey = StrUtil.format(FlyFlowConstant.RedisKeyClass.REDIS_KEY_OF_FLOW_UNIQUE_ID, processInstanceId);
            String value = StrUtil.format(
                    "{}||||{}", activityId, s);
            long score = System.currentTimeMillis();
            zSetOperations.add(redisKey, value,
                    score);
            processInstanceNodeRecordParamDto.setFlowUniqueId(s);

            //存入db
            ParamDataStoreFactory.getInstance().saveAll(redisKey,value,score,tenantId);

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
        StaticLog.info("节点开始了： {} {}  {} ", flowId, executionId, activityName);

        //设置到流程执行本地变量里
        if (StrUtil.isNotBlank(autoJumpBackNodeId)) {
            runtimeService.setVariableLocal(executionId, StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, activityId), autoJumpBackNodeId);
        }

        //清除变量
        StaticLog.info("删除跳转父级的变量：{} 上级id：{}",activityId ,parentNodeId);
        runtimeService.removeVariable(processInstanceId, StrUtil.format(NODE_JUMP_KEY, activityId));
//        runtimeService.removeVariable(executionId, StrUtil.format(REJECT_PASS_AUTO_BACK_KEY, activityId));
    }

}

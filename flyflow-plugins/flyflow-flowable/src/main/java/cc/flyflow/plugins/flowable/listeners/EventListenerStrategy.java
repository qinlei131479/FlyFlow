package cc.flyflow.plugins.flowable.listeners;

import cc.flyflow.plugins.flowable.utils.BizHttpUtil;
import cc.flyflow.plugins.flowable.utils.FlowableUtils;
import cc.flyflow.inner.api.utils.FlowUtil;
import cc.flyflow.inner.api.utils.HttpUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.dto.FlowSettingDto;
import cc.flyflow.outer.api.dto.ProcessInstanceNodeRecordParamDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.flow.HttpSetting;
import cc.flyflow.outer.api.dto.flow.HttpSettingData;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.bean.BeanPath;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.StaticLog;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.engine.RuntimeService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.*;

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
     * @param tenantId
     * @param variables
     * @param nodeUniqueId
     * @param mainNodeId
     */
    default void saveNodeEndEventContent(String flowId, String processInstanceId,
                                         String activityId, String activityName, String tenantId,
                                         Map<String, Object> variables, String nodeUniqueId, String mainNodeId) {

        FlowElement flowNode = FlowableUtils.getFlowNode(processInstanceId, activityId);
        String isEndNode = FlowableUtils.getValueFromExtension(flowNode, FlyFlowConstant.VariableKey.IS_NODE_END_KEY, null);


        ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto = new ProcessInstanceNodeRecordParamDto();
        processInstanceNodeRecordParamDto.setFlowId(flowId);
        processInstanceNodeRecordParamDto.setProcessInstanceId(processInstanceId);
        processInstanceNodeRecordParamDto.setData(JsonUtil.toJSONString(variables));
        processInstanceNodeRecordParamDto.setNodeId(activityId);
        processInstanceNodeRecordParamDto.setMainNodeId(mainNodeId);
        processInstanceNodeRecordParamDto.setNodeName(activityName);
        processInstanceNodeRecordParamDto.setTenantId(tenantId);
        processInstanceNodeRecordParamDto.setNodeUniqueId(nodeUniqueId);

        if (Convert.toBool(isEndNode, false)) {
            processInstanceNodeRecordParamDto.setStartEndMainNodeType(FlyFlowConstant.ProcessMainNodeStartEndType.END);
        }
        BizHttpUtil.endNodeEvent(processInstanceNodeRecordParamDto, tenantId);

        StaticLog.info("节点结束了： {} {}  {}", flowId, nodeUniqueId, activityName);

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
                String result = HttpUtil.flowExtensionHttpRequest(
                        new HttpUtil.ExtensionHttpRequestParams(backNodeNotify, variables, flowId, processInstanceId, null, extraMap, tenantId, activityId, MapUtil.getInt(variables, FlyFlowConstant.VariableKey.NODE_TYPE), FlowUtil.getBizDefineUniqueId(variables), null, nodeUniqueId));

                if (CharSequenceUtil.isNotBlank(result)) {
                    Map<String, Object> resultMap = JsonUtil.parseObject(result, new JsonUtil.TypeReference<R<Map<String, Object>>>() {
                    }).checkOk();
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
     * @param saveNodeStartEventParam
     */
    default void saveNodeStartEventContent(SaveNodeStartEventParam saveNodeStartEventParam) {

        Assert.notBlank(Convert.toStr(saveNodeStartEventParam.nodeUniqueId()));



        FlowElement flowNode = FlowableUtils.getFlowNode(saveNodeStartEventParam.processInstanceId(), saveNodeStartEventParam.activityId());
        String isStartNode = FlowableUtils.getValueFromExtension(flowNode, FlyFlowConstant.VariableKey.IS_NODE_START_KEY, null);
        StaticLog.info("节点：{} {} 是否是开始节点：{} 是否来自多实例:{}", saveNodeStartEventParam.activityId(), saveNodeStartEventParam.activityName(), isStartNode, saveNodeStartEventParam.fromMultiInstanceActivity());

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        Map<String, Object> processVariables = runtimeService.getVariables(saveNodeStartEventParam.executionId());
        if (Convert.toBool(isStartNode, false)) {

            FlowSettingDto flowSettingDto = BizHttpUtil.queryProcessSetting(saveNodeStartEventParam.flowId(), saveNodeStartEventParam.tenantId()).getData();
            HttpSetting frontNodeNotify = flowSettingDto.getFrontNodeNotify();
            if (frontNodeNotify != null && frontNodeNotify.getEnable()) {


                String oriNodeId = FlowableUtils.getNodeIdFromExtension(flowNode);
                HashMap<String, Object> extraMap = MapUtil.newHashMap();
                extraMap.put("oriNodeId", oriNodeId);

                String result = HttpUtil.flowExtensionHttpRequest(
                        new HttpUtil.ExtensionHttpRequestParams(frontNodeNotify, processVariables, saveNodeStartEventParam.flowId(), saveNodeStartEventParam.processInstanceId(), null, extraMap, saveNodeStartEventParam.tenantId(), saveNodeStartEventParam.activityId(), saveNodeStartEventParam.nodeType(), FlowUtil.getBizDefineUniqueId(processVariables), null, saveNodeStartEventParam.nodeUniqueId()));

                if (CharSequenceUtil.isNotBlank(result)) {

                    Map<String, Object> resultMap = JsonUtil.parseObject(result, new JsonUtil.TypeReference<R<Map<String, Object>>>() {
                    }).checkOk();

                    List<HttpSettingData> resultSetting = frontNodeNotify.getResult();
                    for (HttpSettingData httpSettingData : resultSetting) {

                        BeanPath beanPath = new BeanPath(httpSettingData.getField());
                        Object o = beanPath.get(resultMap);


                        runtimeService.setVariable(saveNodeStartEventParam.processInstanceId(), httpSettingData.getValue(), o);
                    }
                }

            }
        }

        ProcessInstanceNodeRecordParamDto processInstanceNodeRecordParamDto = new ProcessInstanceNodeRecordParamDto();
        processInstanceNodeRecordParamDto.setFlowId(saveNodeStartEventParam.flowId());
        processInstanceNodeRecordParamDto.setProcessInstanceId(saveNodeStartEventParam.processInstanceId());
        processInstanceNodeRecordParamDto.setData(JsonUtil.toJSONString(processVariables));
        processInstanceNodeRecordParamDto.setNodeId(saveNodeStartEventParam.activityId());
        processInstanceNodeRecordParamDto.setNodeUniqueId(saveNodeStartEventParam.nodeUniqueId());
        processInstanceNodeRecordParamDto.setMainNodeId(StrUtil.blankToDefault(saveNodeStartEventParam.mainNodeId(),saveNodeStartEventParam.activityId()));
        processInstanceNodeRecordParamDto.setMainNodeUniqueId(saveNodeStartEventParam.mainNodeUniqueId());
        if (Convert.toBool(isStartNode, false)) {
            processInstanceNodeRecordParamDto.setStartEndMainNodeType(FlyFlowConstant.ProcessMainNodeStartEndType.START);
        }
        String parentNodeId = MapUtil.getStr(processVariables, CharSequenceUtil.format(NODE_JUMP_KEY, saveNodeStartEventParam.mainNodeId()));
        //判断是否是驳回节点

        StaticLog.info("{}来自节点{}的跳转", saveNodeStartEventParam.activityId(), parentNodeId);
        processInstanceNodeRecordParamDto.setParentMainNodeId(parentNodeId);
        if (CharSequenceUtil.isNotBlank(parentNodeId)) {
            //从上级节点跳转过来的 存储到本地变量
            runtimeService.setVariableLocal(saveNodeStartEventParam.executionId(), NODE_JUMP_KEY_LOCAL, parentNodeId);



        }

        //是否收到自动跳转回去的节点id
        String autoJumpBackNodeId = MapUtil.getStr(processVariables, CharSequenceUtil.format(REJECT_PASS_AUTO_BACK_KEY,
                saveNodeStartEventParam.activityId()));
        processInstanceNodeRecordParamDto.setAutoJumpToNodeId(autoJumpBackNodeId);


        processInstanceNodeRecordParamDto.setNodeType((saveNodeStartEventParam.nodeType()));


        processInstanceNodeRecordParamDto.setNodeName(saveNodeStartEventParam.activityName());
        processInstanceNodeRecordParamDto.setTenantId(saveNodeStartEventParam.tenantId());
        processInstanceNodeRecordParamDto.setProcessVariables(processVariables);
        BizHttpUtil.startNodeEvent(processInstanceNodeRecordParamDto, saveNodeStartEventParam.tenantId());


        StaticLog.info("节点开始了： {} {}  {} ", saveNodeStartEventParam.flowId(), saveNodeStartEventParam.executionId(), saveNodeStartEventParam.activityName());

        //设置到流程执行本地变量里
        if (CharSequenceUtil.isNotBlank(autoJumpBackNodeId)) {
            runtimeService.setVariableLocal(saveNodeStartEventParam.executionId(), CharSequenceUtil.format(REJECT_PASS_AUTO_BACK_KEY, saveNodeStartEventParam.activityId()), autoJumpBackNodeId);
        }

        //清除变量
        StaticLog.info("删除跳转父级的变量：{} 上级id：{}", saveNodeStartEventParam.activityId(), parentNodeId);
        runtimeService.removeVariable(saveNodeStartEventParam.processInstanceId(), CharSequenceUtil.format(NODE_JUMP_KEY, saveNodeStartEventParam.mainNodeId()));
    }

}

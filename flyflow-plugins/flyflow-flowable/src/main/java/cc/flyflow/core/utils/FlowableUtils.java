package cc.flyflow.core.utils;


import cc.flyflow.core.param.ParamDataStoreFactory;
import cc.flyflow.inner.api.utils.NodeUtil;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.TaskTypeEnum;
import cc.flyflow.outer.api.dto.ParamDataDto;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.TaskDto;
import cc.flyflow.outer.api.dto.flow.node.Node;
import cc.flyflow.outer.api.dto.flow.node.config.Nobody;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.ExtensionAttribute;
import org.flowable.bpmn.model.ExtensionElement;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricActivityInstanceQuery;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.repository.ProcessDefinitionQuery;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.flowable.variable.api.history.HistoricVariableInstanceQuery;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.RedisKeyClass.REDIS_KEY_OF_FLOW_UNIQUE_ID;
import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.STARTER_USER;

@Slf4j
public class FlowableUtils {

    /**
     * 在未结束的流程中 查询审批通过的数据
     *
     * @param processInstanceId
     * @param userId
     * @param tenantId
     * @return
     */
    public static List<TaskDto> queryApproveDataAtUnFinishedProcess(String processInstanceId, String userId,
                                                                    String tenantId) {

        HistoryService historyService = SpringUtil.getBean(HistoryService.class);
        TaskService taskService = SpringUtil.getBean(TaskService.class);


        HistoricVariableInstanceQuery historicVariableInstanceQuery = historyService.createHistoricVariableInstanceQuery();

        HistoricActivityInstanceQuery historicActivityInstanceQuery = historyService.createHistoricActivityInstanceQuery();

        List<HistoricActivityInstance> list = historicActivityInstanceQuery
                .taskAssignee(userId)
                .activityTenantId(tenantId)
                .processInstanceId(processInstanceId)
                .list();


        List<TaskDto> taskDtoList = new ArrayList<>();

        for (HistoricActivityInstance historicActivityInstance : list) {
            Object taskTypeObj = null;

            Object flowUniqueIdObj = null;

            String executionId = historicActivityInstance.getExecutionId();


            String taskId = historicActivityInstance.getTaskId();
            if (taskService.createTaskQuery().taskId(taskId).count() > 0) {
                taskTypeObj = taskService.getVariableLocal(taskId, FlyFlowConstant.VariableKey.TASK_TYPE);
                flowUniqueIdObj = taskService.getVariableLocal(taskId, FlyFlowConstant.VariableKey.FLOW_UNIQUE_ID);

            } else {
                {
                    HistoricVariableInstance historicVariableInstance = historicVariableInstanceQuery.taskId(taskId).variableName(FlyFlowConstant.VariableKey.TASK_TYPE).singleResult();
                    if (historicVariableInstance != null) {
                        taskTypeObj = historicVariableInstance.getValue();
                    }
                }
                {
                    HistoricVariableInstance historicVariableInstance = historicVariableInstanceQuery.taskId(taskId).variableName(FlyFlowConstant.VariableKey.FLOW_UNIQUE_ID).singleResult();
                    if (historicVariableInstance != null) {
                        flowUniqueIdObj = historicVariableInstance.getValue();
                    }
                }
            }


            String taskType = Convert.toStr(taskTypeObj);
            log.info("用户：{} 流程实例：{} 任务类型：{} 任务id:{}  节点：{}", userId, processInstanceId, taskType,
                    taskId, historicActivityInstance.getActivityName());
            if (StrUtil.equals(taskType, TaskTypeEnum.PASS.getValue())) {
                TaskDto taskDto = new TaskDto();
                taskDto.setAssign(userId);
                taskDto.setExecutionId(executionId);
                taskDto.setFlowUniqueId(Convert.toStr(flowUniqueIdObj));
                taskDto.setNodeId(historicActivityInstance.getActivityId());
                taskDto.setTaskName(historicActivityInstance.getActivityName());
                taskDtoList.add(taskDto);
            }
        }

        return taskDtoList;

    }

    public static Map<String, List<ExtensionElement>> generateFlowNodeIdExtensionMap(String nodeId) {
        ExtensionElement extensionElement = generateFlowNodeIdExtension(nodeId);
        return generateFlowExtensionMap(CollUtil.newArrayList(extensionElement));
    }

    public static Map<String, List<ExtensionElement>> generateFlowExtensionMap(List<ExtensionElement> elementList) {
        Map<String, List<ExtensionElement>> extensionElements = new HashMap<>();
        extensionElements.put(FlyFlowConstant.VariableKey.SYS_CODE, elementList);
        return extensionElements;
    }


    public static ExtensionElement generateFlowNodeIdExtension(String nodeId) {
        return generateFlowExtension("nodeId", nodeId);
    }


    public static ExtensionElement generateSequenceFlowIndexExtension(int index) {
        return generateFlowExtension("seqIndex", String.valueOf(index));
    }

    public static Integer getSequenceFlowIndexFromExtension(FlowElement flowElement) {

        return Convert.toInt(getValueFromExtension(flowElement, "seqIndex", null));
    }

    public static ExtensionElement generateFlowExtension(String key, String value) {
        ExtensionElement extensionElement = new ExtensionElement();
        extensionElement.setElementText(value);
        extensionElement.setName(key);
        extensionElement.setNamespacePrefix("flowable");
        extensionElement.setNamespace(key);
        return extensionElement;
    }


    public static String getNodeIdFromExtension(FlowElement flowElement) {

        return getValueFromExtension(flowElement, "nodeId", null);
    }

    public static String getValueFromExtension(FlowElement flowElement, String key, String defaultValue) {
        if (flowElement == null) {
            return defaultValue;
        }

        Map<String, List<ExtensionElement>> listMap = flowElement.getExtensionElements();

        List<ExtensionElement> elementList = listMap.get(key);
        if (CollUtil.isEmpty(elementList)) {
            return defaultValue;
        }
        String elementText = elementList.get(0).getElementText();
        return StrUtil.blankToDefault(elementText, defaultValue);
    }


    public static ExtensionAttribute generate(String key, String val) {
        ExtensionAttribute ea = new ExtensionAttribute();
        ea.setNamespace("flowable");
        ea.setName(key);
        ea.setNamespacePrefix("custom");
        ea.setValue(val);
        return ea;
    }

    /**
     * 获取流程名称
     *
     * @param processDefinitionId
     * @return
     */
    public static String getFlowName(String processDefinitionId) {
        RepositoryService repositoryService = SpringUtil.getBean(RepositoryService.class);
        ProcessDefinition processDefinition = repositoryService.getProcessDefinition(processDefinitionId);
        return processDefinition.getName();
    }

    /**
     * 获取节点数据
     *
     * @param processInstanceId
     * @param nodeId
     * @return
     */
    public static FlowElement getFlowNode(String processInstanceId, String nodeId) {

        RuntimeService runtimeService = SpringUtil.getBean(RuntimeService.class);
        RepositoryService repositoryService = SpringUtil.getBean(RepositoryService.class);
        //获取bpm（模型）对象
        String definitionld = runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).singleResult().getProcessDefinitionId();
        BpmnModel bpmnModel = repositoryService.getBpmnModel(definitionld);
        //传节点定义key获取当前节点
        FlowElement flowElement = bpmnModel.getFlowElement(nodeId);
        return flowElement;
    }

    /**
     * 获取发起人用户id
     *
     * @param execution 执行实例
     * @return
     */
    public static String getStartUserId(DelegateExecution execution) {

        NodeUser rootUser = getStartUser(execution);
        if (rootUser == null) {
            return null;
        }
        return rootUser.getId();
    }

    /**
     * 获取发起人用户
     *
     * @param execution 执行实例
     * @return
     */
    public static NodeUser getStartUser(DelegateExecution execution) {
        Object rootUserObj = execution.getVariable(STARTER_USER);
        if (rootUserObj == null) {
            return null;
        }
        log.info("发起人信息：{}", JsonUtil.toJSONString(rootUserObj));
        List<NodeUser> nodeUserList = JsonUtil.parseArray(JsonUtil.toJSONString(rootUserObj), NodeUser.class);
        if (CollUtil.isEmpty(nodeUserList)) {
            throw new BusinessException("当前流程未设置发起人");
        }
        NodeUser rootUser = nodeUserList.get(0);
        return rootUser;
    }


    /**
     * 通过流程定义id 获取流程id
     *
     * @param processDefinitionId 流程定义id
     * @param tenantId            租户id
     * @return
     */
    public static String getFlowId(String processDefinitionId, String tenantId) {
        RepositoryService repositoryService = SpringUtil.getBean(RepositoryService.class);


        ProcessDefinitionQuery processDefinitionQuery = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(processDefinitionId);
        if (StrUtil.isNotBlank(tenantId)) {
            processDefinitionQuery = processDefinitionQuery.processDefinitionTenantId(tenantId);
        }
        ProcessDefinition processDefinition = processDefinitionQuery

                .singleResult();


        return processDefinition.getKey();
    }


    /**
     * 获取流程实例唯一id
     *
     * @param nodeId
     * @param flowId
     * @param processInstanceId
     * @param tenantId
     * @return
     */
    public static String getFlowUniqueId(String nodeId, String flowId, String processInstanceId, String tenantId) {


        String redisFlowUniqueId = getDbFlowUniqueId(nodeId, flowId, processInstanceId, tenantId);

        return redisFlowUniqueId;
    }

    /**
     * 从数据库中获取flowuniqueid
     *
     * @param nodeId
     * @param flowId
     * @param processInstanceId
     * @param tenantId
     * @return
     */
    private static String getDbFlowUniqueId(String nodeId, String flowId, String processInstanceId, String tenantId) {
        log.info("从数据库中获取flowuniqueid  nodeId:{} flowId:{} processInstanceId:{} tenantId:{}", nodeId, flowId, processInstanceId, tenantId);
        String redisKey = StrUtil.format(REDIS_KEY_OF_FLOW_UNIQUE_ID, processInstanceId);


        List<ParamDataDto> paramDataDtoList = ParamDataStoreFactory.getInstance().queryParamListByGroupKey(redisKey, tenantId);
        log.info("获取的参数：{}", JsonUtil.toJSONString(paramDataDtoList));

        List<SortFlowUniqueId> f = new ArrayList<>();
        for (ParamDataDto paramDataDto : paramDataDtoList) {
            String scoreS = paramDataDto.getData();
            String value = paramDataDto.getParamKey();
            if (StrUtil.startWith(value, nodeId) || StrUtil.startWith(value, FlyFlowConstant.VariableKey.START_NODE)) {
                SortFlowUniqueId sortFlowUniqueId = new SortFlowUniqueId(nodeId, StrUtil.subAfter(value, "||||", true),
                        Convert.toDouble(scoreS));
                f.add(sortFlowUniqueId);
            }
        }


        //查询根节点 找到指定节点的上级节点
        Node rootNode = ParamDataStoreFactory.getInstance().getNode(flowId, FlyFlowConstant.VariableKey.START_NODE, tenantId);
        List<Node> parentNodeUntilRoot = new ArrayList<>();
        NodeUtil.getParentNodeUntilRoot(rootNode, nodeId, parentNodeUntilRoot, false);
        log.info("获取到上级节点数据：{}", JsonUtil.toJSONString(paramDataDtoList));
        for (Node n : parentNodeUntilRoot) {
            for (ParamDataDto paramDataDto : paramDataDtoList) {
                String scoreS = paramDataDto.getData();
                String value = paramDataDto.getParamKey();
                if (StrUtil.startWith(value, n.getId())) {
                    SortFlowUniqueId sortFlowUniqueId = new SortFlowUniqueId(n.getId(), StrUtil.subAfter(value, "||||", true),
                            Convert.toDouble(scoreS));
                    f.add(sortFlowUniqueId);
                    break;
                }
            }
        }
        //排序 找到最新的数据
        CollUtil.sort(f, (o1, o2) -> o2.getScore().compareTo(o1.getScore()));
        String flowUniqueId = f.get(0).getFlowUniqueId();
        return flowUniqueId;
    }

    public static List<String> handleNobodyAssign(Nobody nobody, String flowId,
                                                  String tenantId) {

        if (nobody == null) {
            return new ArrayList<>();
        }


        String handler = nobody.getHandler();

        if (StrUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_ADMIN)) {
            //指派给管理员

            R<String> longR = BizHttpUtil.queryProcessAdmin(flowId, tenantId);

            String adminId = longR.getData();


            return CollUtil.newArrayList(adminId);
        }

        if (StrUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_USER)) {
            //指定用户

            NodeUser nodeUser = nobody.getAssignedUser().get(0);

            return CollUtil.newArrayList(nodeUser.getId());

        }


        return new ArrayList<>();
    }

    @AllArgsConstructor
    @Data
    private static class SortFlowUniqueId {
        private String nodeId;

        private String flowUniqueId;

        private Double score;
    }
}

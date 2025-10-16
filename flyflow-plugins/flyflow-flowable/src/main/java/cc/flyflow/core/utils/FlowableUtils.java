package cc.flyflow.core.utils;


import cc.flyflow.core.vo.response.QueryUserApproveNodeData;
import cc.flyflow.inner.api.dto.node.Node;
import cc.flyflow.inner.api.dto.node.config.Nobody;
import cc.flyflow.outer.api.constants.FlyFlowConstant;
import cc.flyflow.outer.api.constants.TaskTypeEnum;
import cc.flyflow.outer.api.dto.R;
import cc.flyflow.outer.api.dto.form.NodeUser;
import cc.flyflow.outer.api.exception.BusinessException;
import cc.flyflow.outer.api.utils.JsonUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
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
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.repository.ProcessDefinitionQuery;
import org.flowable.variable.api.history.HistoricVariableInstance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cc.flyflow.outer.api.constants.FlyFlowConstant.VariableKey.STARTER_USER;

/**
 * @author huiju
 */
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
    public static List<QueryUserApproveNodeData> queryApproveDataAtUnFinishedProcess(String processInstanceId, String userId,
                                                                                     String tenantId) {

        HistoryService historyService = SpringUtil.getBean(HistoryService.class);
        TaskService taskService = SpringUtil.getBean(TaskService.class);



        List<HistoricActivityInstance> list = historyService.createHistoricActivityInstanceQuery()
                .taskAssignee(userId)
                .activityTenantId(tenantId)
                .processInstanceId(processInstanceId)
                .list();


        List<QueryUserApproveNodeData> taskDtoList = new ArrayList<>();

        for (HistoricActivityInstance historicActivityInstance : list) {
            Object taskTypeObj = null;

            String executionId = historicActivityInstance.getExecutionId();



            //节点唯一id
            HistoricVariableInstance nodeUniqueIdVar =  historyService.createHistoricVariableInstanceQuery()
                    .executionId(executionId)
                    .variableName(FlyFlowConstant.VariableKey.NODE_UNIQUE_ID).singleResult();
            Object nodeUniqueIdObj = nodeUniqueIdVar.getValue();

            String taskId = historicActivityInstance.getTaskId();
            if (taskService.createTaskQuery().taskId(taskId).count() > 0) {
                taskTypeObj = taskService.getVariableLocal(taskId, FlyFlowConstant.VariableKey.TASK_TYPE);

            } else {
                HistoricVariableInstance taskTypeVar =  historyService.createHistoricVariableInstanceQuery().taskId(taskId).variableName(FlyFlowConstant.VariableKey.TASK_TYPE).singleResult();
                if (taskTypeVar != null) {
                    taskTypeObj = taskTypeVar.getValue();
                }

            }


            String taskType = Convert.toStr(taskTypeObj);
            log.info("用户：{} 流程实例：{} 任务类型：{} 任务id:{}  节点：{}", userId, processInstanceId, taskType,
                    taskId, historicActivityInstance.getActivityName());
            if (CharSequenceUtil.equals(taskType, TaskTypeEnum.PASS.getValue())) {
                QueryUserApproveNodeData taskDto = new QueryUserApproveNodeData();
                taskDto.setAssign(userId);
                taskDto.setExecutionId(executionId);
                taskDto.setNodeId(historicActivityInstance.getActivityId());
                taskDto.setNodeUniqueId(Convert.toStr(nodeUniqueIdObj));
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
        return CharSequenceUtil.blankToDefault(elementText, defaultValue);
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
        if (CharSequenceUtil.isNotBlank(tenantId)) {
            processDefinitionQuery = processDefinitionQuery.processDefinitionTenantId(tenantId);
        }
        ProcessDefinition processDefinition = processDefinitionQuery

                .singleResult();


        return processDefinition.getKey();
    }


    public static List<String> handleNobodyAssign(Nobody nobody, String flowId,
                                                  String tenantId, Node node) {

        if (nobody == null) {
            return new ArrayList<>();
        }


        String handler = nobody.getHandler();

        if (CharSequenceUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_ADMIN)) {
            //指派给管理员

            R<String> longR = BizHttpUtil.queryProcessAdmin(flowId, tenantId);

            String adminId = longR.getData();


            return CollUtil.newArrayList(adminId);
        }

        if (CharSequenceUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_TO_USER)) {
            //指定用户

            NodeUser nodeUser = nobody.getAssignedUser().get(0);

            return CollUtil.newArrayList(nodeUser.getId());

        }

        if (CharSequenceUtil.equals(handler, FlyFlowConstant.UserTaskNobodyStrategyClass.USER_TASK_NOBODY_HANDLER_THROW_EXCEPTION)) {
            //抛出异常

            throw new BusinessException(StrUtil.format("节点：『{}』 未指定人员",node.getNodeName()));


        }


        return new ArrayList<>();
    }

}
